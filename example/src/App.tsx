import { View } from 'react-native';
import { SvgUrlView } from 'react-native-svg-render';

export default function App() {
  return (
    <View style={{ flex: 1, justifyContent: 'center', alignItems: 'center' }}>
      <SvgUrlView
        url="https://5326-ee6c-49d2-b4ca-6da636850517Astra-Zeneca-Logo-H-25.svg"
        width={300}
        height={300}
        showSkeleton={true}
        failedPlaceholder={'https://iili.io/KemzalR.md.jpg'}
      />
    </View>
  );
}
