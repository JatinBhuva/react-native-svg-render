require "json"

package = JSON.parse(File.read(File.join(__dir__, "package.json")))

Pod::Spec.new do |s|
  s.name         = "SvgUrl"
  s.version      = package["version"]
  s.summary      = package["description"]
  s.homepage     = package["homepage"]
  s.license      = package["license"]
  s.authors      = package["author"]
  s.platforms    = { :ios => "12.0" }

  s.source       = { :git => "https://github.com/JatinBhuva/react-native-svg-url.git", :tag => "#{s.version}" }

  s.source_files = "ios/**/*.{h,m,mm,cpp}"
  s.private_header_files = "ios/**/*.h"

  # React dependency
  s.dependency "React-Core"

  # Required native libraries
  s.dependency "SVGKit"
  s.dependency "CocoaLumberjack", "~> 3.7"

  # Fix missing <cstdint> + module issues
  s.pod_target_xcconfig = {
    "CLANG_CXX_LANGUAGE_STANDARD" => "gnu++17",
    "CLANG_CXX_LIBRARY" => "libc++",
    "HEADER_SEARCH_PATHS" => "$(SDKROOT)/usr/include",
    "CLANG_ENABLE_MODULES" => "YES"
  }

  install_modules_dependencies(s)
end
