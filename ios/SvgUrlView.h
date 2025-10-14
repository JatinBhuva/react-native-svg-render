#import <React/RCTViewComponentView.h>
#import <UIKit/UIKit.h>

#ifndef SvgUrlViewNativeComponent_h
#define SvgUrlViewNativeComponent_h

NS_ASSUME_NONNULL_BEGIN

@interface SvgUrlView : RCTViewComponentView

@property (nonatomic, copy) NSString *uri;
@property (nonatomic, strong) NSNumber *width;
@property (nonatomic, strong) NSNumber *height;

@end

NS_ASSUME_NONNULL_END

#endif /* SvgUrlViewNativeComponent_h */
