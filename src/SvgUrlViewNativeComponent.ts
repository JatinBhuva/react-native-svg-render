import { codegenNativeComponent, type ViewProps } from 'react-native';
import type { Int32 } from 'react-native/Libraries/Types/CodegenTypes';

interface SvgUrlViewProps extends ViewProps {
  uri: string;
  width?: Int32;
  height?: Int32;
}

export default codegenNativeComponent<SvgUrlViewProps>('SvgUrlView');
