import { ScrollView } from 'react-native';
import { SvgUrlView } from 'react-native-svg-render';

export default function App() {
  const data = [
    'https://dev.w3.org/SVG/tools/svgweb/samples/svg-files/accessible.svg',
    'https://dev.w3.org/SVG/tools/svgweb/samples/svg-files/anim1.svg',
    'https://dev.w3.org/SVG/tools/svgweb/samples/svg-files/car.svg',
    'https://delta.larvol.com/LarvolConferenceIterationLogos/1991bac6-0cb3-4740-9d35-2df60be5ced1/ac22c5c9-d58b-4dcd-a391-779ac082cfd337-JSMO-W-55.svg',
    'https://dev.w3.org/SVG/tools/svgweb/samples/svg-files/git.svg',
    'https://dev.w3.org/SVG/tools/svgweb/samples/svg-files/AJ_Digital_Camera.svg',
  ];
  return (
    <ScrollView>
      {data.map((url, index) => (
        <SvgUrlView
          key={index}
          url={url}
          width={200}
          height={200}
          placeholder={
            'https://fastly.picsum.photos/id/297/200/300.jpg?hmac=SF0Y51mRP7i6CoLBIuliqQwDIUJNyf63_r3xhamVSLE'
          }
          failedPlaceholder={
            'https://fastly.picsum.photos/id/297/200/300.jpg?hmac=SF0Y51mRP7i6CoLBIuliqQwDIUJNyf63_r3xhamVSLE'
          }
        />
      ))}
    </ScrollView>
  );
}
