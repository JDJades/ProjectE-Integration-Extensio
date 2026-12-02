function initializeCoreMod() {
    var ASMAPI = Java.type('net.minecraftforge.coremod.api.ASMAPI');
    var Opcodes = Java.type('org.objectweb.asm.Opcodes');

    return {
        'esoteric_sorcerer_attribute_defaults': {
            'target': {
                'type': 'METHOD',
                'class': 'com.inolia_zaicek.barrier_spell.entity.mobs.EsotericSorcererEntity',
                'methodName': 'prepareAttributes',
                'methodDesc': '()Lnet/minecraft/world/entity/ai/attributes/AttributeSupplier$Builder;'
            },
            'transformer': function (method) {
                // Forge registers these attributes before loading the common config.
                var configReads = [];
                for (var insn = method.instructions.getFirst(); insn !== null; insn = insn.getNext()) {
                    if (insn.getOpcode() === Opcodes.INVOKEVIRTUAL &&
                        String(insn.owner) === 'net/minecraftforge/common/ForgeConfigSpec$DoubleValue' &&
                        String(insn.name) === 'get' && String(insn.desc) === '()Ljava/lang/Object;') {
                        configReads.push(insn);
                    }
                }
                if (configReads.length !== 7) {
                    ASMAPI.log('WARN', 'Esoteric Sorcerer attribute config reads did not match version 1.4.0');
                    return method;
                }
                for (var index = 0; index < configReads.length; index++) {
                    configReads[index].name = 'getDefault';
                }
                ASMAPI.log('INFO', 'Using Esoteric Sorcerer defaults for development attribute registration');
                return method;
            }
        }
    };
}
