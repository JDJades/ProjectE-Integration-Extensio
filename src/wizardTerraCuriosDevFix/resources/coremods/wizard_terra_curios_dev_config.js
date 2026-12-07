function initializeCoreMod() {
    var ASMAPI = Java.type('net.minecraftforge.coremod.api.ASMAPI');
    var Opcodes = Java.type('org.objectweb.asm.Opcodes');
    var InsnList = Java.type('org.objectweb.asm.tree.InsnList');
    var FieldInsnNode = Java.type('org.objectweb.asm.tree.FieldInsnNode');
    var MethodInsnNode = Java.type('org.objectweb.asm.tree.MethodInsnNode');
    var JumpInsnNode = Java.type('org.objectweb.asm.tree.JumpInsnNode');
    var LabelNode = Java.type('org.objectweb.asm.tree.LabelNode');

    function constructorDefaults(className, expectedReads) {
        return {
            'target': {
                'type': 'METHOD',
                'class': 'com.inolia_zaicek.wizard_terra_cuiros.' + className,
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
                    ASMAPI.log('WARN', 'Unexpected Wizard Terra Curios ' + className + ' config read count: ' + reads.length);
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
        'wizard_terra_curios_feather_defaults': constructorDefaults('Register.buff.FeatherBuff', 1),
        'wizard_terra_curios_icebound_defaults': constructorDefaults('Register.buff.IceboundBuff', 2),
        'wizard_terra_curios_harpy_charm_defaults': constructorDefaults('Item.Curios.Range.HarpyCharmItem', 1),
        'wizard_terra_curios_phoenix_quiver_defaults': constructorDefaults('Item.Curios.Range.PhoenixQuiverItem', 2),
        'wizard_terra_curios_silver_bracer_defaults': constructorDefaults('Item.Curios.Summon.SilverBracerItem', 1),
        'wizard_terra_curios_silver_shield_defaults': constructorDefaults('Item.Curios.Summon.SilverShieldItem', 2),
        'wizard_terra_curios_twilight_grasp_defaults': constructorDefaults('Item.Curios.Summon.TwilightGraspItem', 1),
        'wizard_terra_curios_wicked_armlet_defaults': constructorDefaults('Item.Curios.Summon.WickedArmletItem', 1),
        'wizard_terra_curios_wicked_claws_defaults': constructorDefaults('Item.Curios.Summon.WickedClawsItem', 1),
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
                    ASMAPI.log('WARN', 'Unexpected Wizard Terra Curios laudanum config read count: ' + reads.length);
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
                    ASMAPI.log('WARN', 'Unexpected Wizard Terra Curios multiplier config read count: ' + reads.length);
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
