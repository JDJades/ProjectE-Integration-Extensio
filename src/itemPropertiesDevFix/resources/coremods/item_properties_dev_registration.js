function initializeCoreMod() {
    var Opcodes = Java.type('org.objectweb.asm.Opcodes');

    return {
        'serialize_item_property_registration': {
            'target': {
                'type': 'METHOD',
                'class': 'net.minecraft.client.renderer.item.ItemProperties',
                'methodName': 'register',
                'methodDesc': '(Lnet/minecraft/world/item/Item;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/renderer/item/ItemPropertyFunction;)V'
            },
            'transformer': function (method) {
                // Model registration and client setup can both write Forge's item property map.
                method.access |= Opcodes.ACC_SYNCHRONIZED;
                return method;
            }
        }
    };
}
