function initializeCoreMod() {
    var ASMAPI = Java.type('net.minecraftforge.coremod.api.ASMAPI');
    var Opcodes = Java.type('org.objectweb.asm.Opcodes');
    var LdcInsnNode = Java.type('org.objectweb.asm.tree.LdcInsnNode');

    return {
        'fantasy_ending_dev_log_path': {
            'target': {
                'type': 'METHOD',
                'class': 'com.mega.uom.coremod.FantasyEndingCore',
                'methodName': 'getCustomLogFile',
                'methodDesc': '()Ljava/io/File;'
            },
            'transformer': function (method) {
                // The upstream Mixin plugin calls this during its own initialization.
                for (var insn = method.instructions.getFirst(); insn !== null; insn = insn.getNext()) {
                    if (insn.getOpcode() === Opcodes.LDC &&
                        String(insn.cst) === 'E:\\CollapsingWorld\\System-e\\uom\\az.txt') {
                        method.instructions.set(insn, new LdcInsnNode('fantasy_ending_logs.txt'));
                        ASMAPI.log('INFO', 'Redirected Fantasy Ending development log to fantasy_ending_logs.txt');
                        return method;
                    }
                }
                ASMAPI.log('WARN', 'Fantasy Ending development log path did not match the expected 2.7.20 path');
                return method;
            }
        },
        'fantasy_ending_dev_without_agent': {
            'target': {
                'type': 'METHOD',
                'class': 'com.mega.uom.coremod.FantasyEndingMixinPlugin',
                'methodName': '<clinit>',
                'methodDesc': '()V'
            },
            'transformer': function (method) {
                // In a Gradle workspace, the upstream attach path expects the author's fe_agent.jar.
                for (var insn = method.instructions.getFirst(); insn !== null; insn = insn.getNext()) {
                    if (insn.getOpcode() === Opcodes.INVOKESTATIC &&
                        String(insn.owner) === 'com/mega/uom/coremod/FantasyEndingCore' &&
                        String(insn.name) === 'execute' && String(insn.desc) === '()V') {
                        insn.name = 'executeWithoutAgent';
                        ASMAPI.log('INFO', 'Using Fantasy Ending development startup without its Java agent');
                        return method;
                    }
                }
                ASMAPI.log('WARN', 'Fantasy Ending agent call did not match the expected 2.7.20 initializer');
                return method;
            }
        }
    };
}
