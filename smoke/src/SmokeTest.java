import com.jetbrains.cidr.execution.simulatorSupport.SimulatorDeviceType;

public class SmokeTest {
    public static void main(String[] args) {
        System.out.println("calling intFromNumberOrString(42)...");
        System.out.println("  -> " + SimulatorDeviceType.intFromNumberOrString(42));
        System.out.println("calling intFromNumberOrString(null)...");
        try {
            int r = SimulatorDeviceType.intFromNumberOrString(null);
            System.out.println("  -> " + r + "  (patched: agent caught null)");
        } catch (NullPointerException npe) {
            System.out.println("  -> NPE  (unpatched: reproduces the upstream bug)");
        }
    }
}
