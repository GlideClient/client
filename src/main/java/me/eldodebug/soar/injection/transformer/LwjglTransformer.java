package me.eldodebug.soar.injection.transformer;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.MultiANewArrayInsnNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

import java.util.List;

public class LwjglTransformer implements IClassTransformer {
    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null) return null;

        if ("org.lwjgl.nanovg.NanoVGGLConfig".equals(name)) {
            ClassReader reader = new ClassReader(basicClass);
            ClassNode node = new ClassNode();
            reader.accept(node, ClassReader.EXPAND_FRAMES);
            for (MethodNode method : node.methods) {
                if ("configGL".equals(method.name)) {
                    InsnList list = new InsnList();
                    list.add(new VarInsnNode(Opcodes.LLOAD, 0));
                    list.add(new TypeInsnNode(Opcodes.NEW, "me/eldodebug/soar/injection/transformer/Lwjgl2FunctionProvider"));
                    list.add(new InsnNode(Opcodes.DUP));
                    list.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,
                            "me/eldodebug/soar/injection/transformer/Lwjgl2FunctionProvider", "<init>", "()V", false));
                    list.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                            "org/lwjgl/nanovg/NanoVGGLConfig", "config",
                            "(JLorg/lwjgl/system/FunctionProvider;)V", false));
                    list.add(new InsnNode(Opcodes.RETURN));
                    method.instructions.clear();
                    method.instructions.insert(list);
                }
            }
            ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_FRAMES);
            node.accept(writer);
            return writer.toByteArray();
        }

        if ("org.lwjgl.MacOSXSysImplementation".equals(name)) {
            ClassReader reader = new ClassReader(basicClass);
            ClassNode node = new ClassNode();
            reader.accept(node, 0);
            for (MethodNode method : node.methods) {
                if ("<clinit>".equals(method.name)) {
                    method.instructions.clear();
                    method.instructions.add(new InsnNode(Opcodes.RETURN));
                }
            }
            ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            node.accept(writer);
            return writer.toByteArray();
        }

        if (name != null && !name.startsWith("org.lwjgl.") && !name.startsWith("com.glideclient.")) {
            ClassNode node = new ClassNode();
            new ClassReader(basicClass).accept(node, 0);
            if (!remap(node)) return basicClass;
            ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            node.accept(writer);
            return writer.toByteArray();
        }
        return basicClass;
    }

    private static boolean remap(ClassNode node) {
        boolean changed = false;
        for (MethodNode method : node.methods) {
            String methodDescriptor = mapDescriptor(method.desc);
            if (!methodDescriptor.equals(method.desc)) {
                method.desc = methodDescriptor;
                changed = true;
            }
            for (int i = 0; i < method.instructions.size(); i++) {
                AbstractInsnNode instruction = method.instructions.get(i);
                if (instruction instanceof MethodInsnNode) {
                    MethodInsnNode call = (MethodInsnNode) instruction;
                    String owner = mapInternal(call.owner);
                    String descriptor = mapDescriptor(call.desc);
                    if (!owner.equals(call.owner) || !descriptor.equals(call.desc)) {
                        call.owner = owner;
                        call.desc = descriptor;
                        changed = true;
                    }
                } else if (instruction instanceof FieldInsnNode) {
                    FieldInsnNode field = (FieldInsnNode) instruction;
                    String owner = mapInternal(field.owner);
                    String descriptor = mapDescriptor(field.desc);
                    if (!owner.equals(field.owner) || !descriptor.equals(field.desc)) {
                        field.owner = owner;
                        field.desc = descriptor;
                        changed = true;
                    }
                } else if (instruction instanceof TypeInsnNode) {
                    TypeInsnNode type = (TypeInsnNode) instruction;
                    String mapped = mapInternal(type.desc);
                    if (!mapped.equals(type.desc)) { type.desc = mapped; changed = true; }
                } else if (instruction instanceof MultiANewArrayInsnNode) {
                    MultiANewArrayInsnNode array = (MultiANewArrayInsnNode) instruction;
                    String mapped = mapDescriptor(array.desc);
                    if (!mapped.equals(array.desc)) { array.desc = mapped; changed = true; }
                } else if (instruction instanceof LdcInsnNode && ((LdcInsnNode) instruction).cst instanceof Type) {
                    Type type = (Type) ((LdcInsnNode) instruction).cst;
                    String mapped = mapDescriptor(type.getDescriptor());
                    if (!mapped.equals(type.getDescriptor())) {
                        ((LdcInsnNode) instruction).cst = Type.getType(mapped);
                        changed = true;
                    }
                } else if (instruction instanceof FrameNode) {
                    changed |= remapFrame(((FrameNode) instruction).local);
                    changed |= remapFrame(((FrameNode) instruction).stack);
                }
            }
        }
        return changed;
    }

    private static boolean remapFrame(List<Object> frame) {
        if (frame == null) return false;
        boolean changed = false;
        for (int i = 0; i < frame.size(); i++) {
            if (frame.get(i) instanceof String) {
                String value = (String) frame.get(i);
                String mapped = mapInternal(value);
                if (!mapped.equals(value)) { frame.set(i, mapped); changed = true; }
            }
        }
        return changed;
    }

    private static String mapInternal(String name) {
        if (name == null) return null;
        switch (name) {
            case "org/lwjgl/Sys": return "com/glideclient/lwjgl/Sys";
            case "org/lwjgl/input/Keyboard": return "com/glideclient/lwjgl/input/Keyboard";
            case "org/lwjgl/input/Mouse": return "com/glideclient/lwjgl/input/Mouse";
            case "org/lwjgl/opengl/Display": return "com/glideclient/lwjgl/opengl/Display";
            case "org/lwjgl/opengl/DisplayMode": return "com/glideclient/lwjgl/opengl/DisplayMode";
            default: return name;
        }
    }

    private static String mapDescriptor(String descriptor) {
        if (descriptor == null) return null;
        return descriptor
                .replace("Lorg/lwjgl/Sys;", "Lcom/glideclient/lwjgl/Sys;")
                .replace("Lorg/lwjgl/input/Keyboard;", "Lcom/glideclient/lwjgl/input/Keyboard;")
                .replace("Lorg/lwjgl/input/Mouse;", "Lcom/glideclient/lwjgl/input/Mouse;")
                .replace("Lorg/lwjgl/opengl/Display;", "Lcom/glideclient/lwjgl/opengl/Display;")
                .replace("Lorg/lwjgl/opengl/DisplayMode;", "Lcom/glideclient/lwjgl/opengl/DisplayMode;");
    }
}
