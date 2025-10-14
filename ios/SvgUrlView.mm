#import "SvgUrlView.h"
#import <SVGKit/SVGKit.h>
#import <react/renderer/components/SvgUrlViewSpec/ComponentDescriptors.h>
#import <react/renderer/components/SvgUrlViewSpec/Props.h>
#import <react/renderer/components/SvgUrlViewSpec/RCTComponentViewHelpers.h>

// This import gives access to the registration macro
#if __has_include("RCTFabricComponentsPlugins.h")
#import "RCTFabricComponentsPlugins.h"
#endif

using namespace facebook::react;

@interface SvgUrlView () <RCTSvgUrlViewViewProtocol>
@end

@implementation SvgUrlView {
    SVGKFastImageView *_svgView;
    NSString *_lastLoadedURI;
}

+ (ComponentDescriptorProvider)componentDescriptorProvider
{
    return concreteComponentDescriptorProvider<SvgUrlViewComponentDescriptor>();
}

#pragma mark - Cache

+ (NSCache<NSString *, SVGKImage *> *)imageCache {
    static NSCache<NSString *, SVGKImage *> *cache = nil;
    static dispatch_once_t onceToken;
    dispatch_once(&onceToken, ^{
        cache = [[NSCache alloc] init];
        cache.countLimit = 50;
    });
    return cache;
}

#pragma mark - Init

- (instancetype)initWithFrame:(CGRect)frame
{
    if (self = [super initWithFrame:frame]) {
        static const auto defaultProps = std::make_shared<const SvgUrlViewProps>();
        _props = defaultProps;

        self.contentView = [[UIView alloc] init];
        self.contentView.backgroundColor = [UIColor clearColor];
        [self addSubview:self.contentView];
    }
    return self;
}

#pragma mark - Update Props

- (void)updateProps:(Props::Shared const &)props oldProps:(Props::Shared const &)oldProps
{
    const auto &newProps = *std::static_pointer_cast<const SvgUrlViewProps>(props);
    const auto &old = *std::static_pointer_cast<const SvgUrlViewProps>(_props);

    if (old.uri != newProps.uri) {
        NSString *uri = [NSString stringWithUTF8String:newProps.uri.c_str()];
        self.uri = uri;
    }

    if (old.width != newProps.width) {
        self.width = @(newProps.width);
    }

    if (old.height != newProps.height) {
        self.height = @(newProps.height);
    }

    [super updateProps:props oldProps:oldProps];
}

#pragma mark - Setters

- (void)setUri:(NSString *)uri {
    if (!uri || [uri isEqualToString:_uri]) return;
    _uri = [uri copy];
    [self loadSVG];
}

- (void)setWidth:(NSNumber *)width {
    _width = width;
    [self updateLayoutIfNeeded];
}

- (void)setHeight:(NSNumber *)height {
    _height = height;
    [self updateLayoutIfNeeded];
}

#pragma mark - SVG Handling

- (void)loadSVG {
    if (!_uri || _uri.length == 0) return;

    if ([_uri isEqualToString:_lastLoadedURI]) {
        [self updateLayoutIfNeeded];
        return;
    }

    _lastLoadedURI = [_uri copy];

    [_svgView removeFromSuperview];
    _svgView = nil;

    SVGKImage *cachedImage = [[[self class] imageCache] objectForKey:_uri];
    if (cachedImage) {
        [self renderSVG:cachedImage];
        return;
    }

    dispatch_async(dispatch_get_global_queue(DISPATCH_QUEUE_PRIORITY_HIGH, 0), ^{
        NSURL *url = [NSURL URLWithString:self->_uri];
        if (!url) {
            NSLog(@"❌ Invalid SVG URL: %@", self->_uri);
            return;
        }

        NSData *data = [NSData dataWithContentsOfURL:url];
        if (!data) {
            NSLog(@"❌ Failed to fetch data from %@", self->_uri);
            return;
        }

        SVGKImage *svgImage = [SVGKImage imageWithData:data];
        if (!svgImage) {
            NSLog(@"❌ Failed to parse SVG from %@", self->_uri);
            return;
        }

        [[[self class] imageCache] setObject:svgImage forKey:self->_uri];

        dispatch_async(dispatch_get_main_queue(), ^{
            [self renderSVG:svgImage];
        });
    });
}

- (void)renderSVG:(SVGKImage *)svgImage {
    if (!svgImage) return;

    [_svgView removeFromSuperview];
    _svgView = [[SVGKFastImageView alloc] initWithSVGKImage:svgImage];
    _svgView.backgroundColor = [UIColor clearColor];
    _svgView.clipsToBounds = YES;

    [self.contentView addSubview:_svgView];
    [self updateLayoutIfNeeded];
}

- (void)updateLayoutIfNeeded {
    if (!_svgView) return;

    SVGKImage *svgImage = _svgView.image;
    if (!svgImage) return;

    CGFloat targetWidth = self.width ? [self.width floatValue] : svgImage.size.width;
    CGFloat targetHeight = self.height ? [self.height floatValue] : svgImage.size.height;

    CGFloat aspectRatio = svgImage.size.width / svgImage.size.height;
    CGFloat finalWidth, finalHeight;

    if (targetWidth / targetHeight > aspectRatio) {
        finalHeight = targetHeight;
        finalWidth = finalHeight * aspectRatio;
    } else {
        finalWidth = targetWidth;
        finalHeight = finalWidth / aspectRatio;
    }

    CGFloat originX = (targetWidth - finalWidth) / 2.0;
    CGFloat originY = (targetHeight - finalHeight) / 2.0;

    _svgView.frame = CGRectMake(originX, originY, finalWidth, finalHeight);
}

Class<RCTComponentViewProtocol> SvgUrlViewCls(void) {
    return SvgUrlView.class;
}

@end

// ✅ Register component view safely if macro exists
#ifdef RCT_REGISTER_COMPONENT_VIEW
RCT_REGISTER_COMPONENT_VIEW(SvgUrlView)
#endif
