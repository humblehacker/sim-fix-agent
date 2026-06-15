import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.security.ProtectionDomain;

public final class SimFixAgent {
    static final String TARGET = "com/jetbrains/cidr/execution/simulatorSupport/SimulatorDeviceType";

    public static void premain(String args, Instrumentation inst) {
        System.out.println("[sim-fix-agent] loaded; will patch " + TARGET);
        inst.addTransformer(new ClassFileTransformer() {
            @Override
            public byte[] transform(ClassLoader loader, String name, Class<?> classBeingRedefined,
                                   ProtectionDomain pd, byte[] classfileBuffer) {
                if (!TARGET.equals(name)) return null;
                try {
                    ClassReader cr = new ClassReader(classfileBuffer);
                    ClassWriter cw = new ClassWriter(cr, ClassWriter.COMPUTE_FRAMES) {
                        @Override
                        protected String getCommonSuperClass(String t1, String t2) {
                            try { return super.getCommonSuperClass(t1, t2); }
                            catch (Throwable t) { return "java/lang/Object"; }
                        }
                    };
                    cr.accept(new ClassVisitor(Opcodes.ASM9, cw) {
                        @Override
                        public MethodVisitor visitMethod(int access, String mName, String desc,
                                                        String sig, String[] exceptions) {
                            MethodVisitor mv = super.visitMethod(access, mName, desc, sig, exceptions);
                            if ("intFromNumberOrString".equals(mName)
                                    && "(Ljava/lang/Object;)I".equals(desc)) {
                                return new MethodVisitor(Opcodes.ASM9, mv) {
                                    @Override
                                    public void visitCode() {
                                        super.visitCode();
                                        Label cont = new Label();
                                        super.visitVarInsn(Opcodes.ALOAD, 0);
                                        super.visitJumpInsn(Opcodes.IFNONNULL, cont);
                                        super.visitInsn(Opcodes.ICONST_0);
                                        super.visitInsn(Opcodes.IRETURN);
                                        super.visitLabel(cont);
                                    }
                                };
                            }
                            return mv;
                        }
                    }, 0);
                    System.out.println("[sim-fix-agent] patched " + TARGET);
                    return cw.toByteArray();
                } catch (Throwable t) {
                    System.err.println("[sim-fix-agent] patch failed, leaving class untouched: " + t);
                    return null;
                }
            }
        }, true);
    }
}
