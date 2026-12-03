function initializeCoreMod() {
    var ASMAPI = Java.type('net.minecraftforge.coremod.api.ASMAPI');
    var Opcodes = Java.type('org.objectweb.asm.Opcodes');
    var InsnList = Java.type('org.objectweb.asm.tree.InsnList');
    var FieldInsnNode = Java.type('org.objectweb.asm.tree.FieldInsnNode');
    var MethodInsnNode = Java.type('org.objectweb.asm.tree.MethodInsnNode');
    var JumpInsnNode = Java.type('org.objectweb.asm.tree.JumpInsnNode');
    var LabelNode = Java.type('org.objectweb.asm.tree.LabelNode');

    function effectDefaults(className, expectedReads) {
        return {
            'target': {
                'type': 'METHOD',
                'class': 'com.inolia_zaicek.wizard_terra_cuiros.Register.buff.' + className,
                'methodName': '<init>',
                'methodDesc': '()V'
            },
            'transformer': function (method) {
                var reads = [];
                for (var insn = method.instructions.getFirst(); insn !== null; insn = insn.getNext()) {
                    if (insn.getOpcode() === Opcodes.INVOKEVIRTUAL &&
                        String(insn.owner) === 'net/minecraftforge/common/ForgeConfigSpec$DoubleValue' &&
                        String(insn.name) === 'get' && String(insn.desc) === '()Ljava/lang/Object;') {
                        reads.push(insn);
                    }
                }
                if (reads.length !== expectedReads) {
                    ASMAPI.log('WARN', 'Wizard Terra Curios ' + className + ' config reads did not match version 1.6.52');
                    return method;
                }
                for (var i = 0; i < reads.length; i++) {
                    reads[i].name = 'getDefault';
                }
                ASMAPI.log('INFO', 'Using Wizard Terra Curios ' + className + ' defaults during registration');
                return method;
            }
        };
    }

    return {
        'wizard_terra_curios_feather_defaults': effectDefaults('FeatherBuff', 1),
        'wizard_terra_curios_icebound_defaults': effectDefaults('IceboundBuff', 2),
        'wizard_terra_curios_laudanum_defaults': {
            'target': {
                'type': 'METHOD',
                'class': 'com.inolia_zaicek.wizard_terra_cuiros.Mechanics.LaudanumMechanic',
                'methodName': '<clinit>',
                'methodDesc': '()V'
            },
            'transformer': function (method) {
                var reads = [];
                for (var insn = method.instructions.getFirst(); insn !== null; insn = insn.getNext()) {
                    if (insn.getOpcode() === Opcodes.INVOKEVIRTUAL &&
                        String(insn.owner) === 'net/minecraftforge/common/ForgeConfigSpec$DoubleValue' &&
                        String(insn.name) === 'get' && String(insn.desc) === '()Ljava/lang/Object;') {
                        reads.push(insn);
                    }
                }
                if (reads.length !== 20) {
                    ASMAPI.log('WARN', 'Wizard Terra Curios laudanum config reads did not match version 1.6.52');
                    return method;
                }
                for (var i = 0; i < reads.length; i++) {
                    reads[i].name = 'getDefault';
                }
                ASMAPI.log('INFO', 'Using Wizard Terra Curios laudanum defaults during development startup');
                return method;
            }
        },
        'wizard_terra_curios_multiplier_config': {
            'target': {
                'type': 'METHOD',
                'class': 'com.inolia_zaicek.wizard_terra_cuiros.Config.WTCConfig',
                'methodName': 'multiplierOperation',
                'methodDesc': '()Lnet/minecraft/world/entity/ai/attributes/AttributeModifier$Operation;'
            },
            'transformer': function (method) {
                var reads = [];
                for (var insn = method.instructions.getFirst(); insn !== null; insn = insn.getNext()) {
                    if (insn.getOpcode() === Opcodes.INVOKEVIRTUAL &&
                        String(insn.owner) === 'net/minecraftforge/common/ForgeConfigSpec$BooleanValue' &&
                        String(insn.name) === 'get' && String(insn.desc) === '()Ljava/lang/Object;') {
                        reads.push(insn);
                    }
                }
                if (reads.length !== 1) {
                    ASMAPI.log('WARN', 'Wizard Terra Curios multiplier config read did not match version 1.6.52');
                    return method;
                }
                // Leave the BooleanValue on the stack and choose its default only until the spec loads.
                var loaded = new LabelNode();
                var done = new LabelNode();
                var branch = new InsnList();
                branch.add(new FieldInsnNode(Opcodes.GETSTATIC,
                    'com/inolia_zaicek/wizard_terra_cuiros/Config/WTCConfig', 'SPEC',
                    'Lnet/minecraftforge/common/ForgeConfigSpec;'));
                branch.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,
                    'net/minecraftforge/common/ForgeConfigSpec', 'isLoaded', '()Z', false));
                branch.add(new JumpInsnNode(Opcodes.IFNE, loaded));
                branch.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,
                    'net/minecraftforge/common/ForgeConfigSpec$BooleanValue', 'getDefault', '()Ljava/lang/Object;', false));
                branch.add(new JumpInsnNode(Opcodes.GOTO, done));
                branch.add(loaded);
                branch.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,
                    'net/minecraftforge/common/ForgeConfigSpec$BooleanValue', 'get', '()Ljava/lang/Object;', false));
                branch.add(done);
                method.instructions.insertBefore(reads[0], branch);
                method.instructions.remove(reads[0]);
                ASMAPI.log('INFO', 'Using Wizard Terra Curios multiplier default until configuration loads');
                return method;
            }
        }
    };
}
