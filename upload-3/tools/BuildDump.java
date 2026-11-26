import com.thewatcher.gen.*;
import java.io.*;
import java.util.Random;

/** Runs the mod's real overworld builds onto flat grass and dumps them for the preview renderer. */
public class BuildDump {
    public static void main(String[] a) throws Exception {
        RealmDump.Grid g = new RealmDump.Grid(0, 0, 0, 380, 100, 76);
        for (int x = 0; x < 380; x++) for (int z = 0; z < 76; z++) {
            for (int y = 0; y < 59; y++) g.set(x, y, z, y < 55 ? B.STONE : B.DIRT);
            g.set(x, 59, z, B.GRASS_BLOCK);
        }
        Builds.Kind[] ks = Builds.Kind.values();
        for (int i = 0; i < ks.length; i++) Builds.build(ks[i], g, 20 + i * 37, 60, 38, new Random(1234 + i));
        try (DataOutputStream o = new DataOutputStream(new BufferedOutputStream(new FileOutputStream("realm_builds.bin")))) {
            o.writeInt(g.x0); o.writeInt(g.y0); o.writeInt(g.z0); o.writeInt(g.sx); o.writeInt(g.sy); o.writeInt(g.sz);
            o.write(g.g);
        }
        try (PrintWriter p = new PrintWriter("blocks.txt")) { for (B b : B.values()) p.println(b.name()); }
        System.out.println("builds dumped");
    }
}
