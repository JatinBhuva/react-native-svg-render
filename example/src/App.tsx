import { FlatList, ScrollView, View } from 'react-native';
import { SvgUrlView } from 'react-native-svg-render';

export default function App() {
  const data = [
    'https://dev.w3.org/SVG/tools/svgweb/samples/svg-files/accessible.svg',
    'https://dev.w3.org/SVG/tools/svgweb/samples/svg-files/anim1.svg',
    'https://dev.w3.org/SVG/tools/svgweb/samples/svg-files/car.svg',
    'https://dev.w3.org/SVG/tools/svgweb/samples/svg-files/git.svg',
    'https://dev.w3.org/SVG/tools/svgweb/samples/svg-files/AJ_Digital_Camera.svg',
   ];
  return (
    <ScrollView>
      {data.map((url, index) => (
        <SvgUrlView key={index} url={url} width={200} height={200} />
      ))}
    </ScrollView>
  );
}
