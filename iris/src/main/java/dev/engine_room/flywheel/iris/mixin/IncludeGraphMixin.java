package dev.engine_room.flywheel.iris.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.engine_room.flywheel.iris.compile.patches.ContractPatches;
import net.irisshaders.iris.shaderpack.include.IncludeGraph;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.nio.file.Files;
import java.nio.file.Path;

@Mixin(value = IncludeGraph.class, remap = false)
abstract class IncludeGraphMixin {
    // Only bypass readFile for synthetic files that do not exist on disk; real pack files go through readFile
    // so downstream @Inject(method = "readFile", at = @At("RETURN")) mods (e.g. Cubism) still see them.
    @WrapOperation(method = "<init>(Ljava/nio/file/Path;Lcom/google/common/collect/ImmutableList;Z)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/irisshaders/iris/shaderpack/include/IncludeGraph;readFile(Ljava/nio/file/Path;)Ljava/lang/String;"))
    private String flywheel$syntheticSource(Path path, Operation<String> original) {
        if (!Files.exists(path)) {
            String patched = ContractPatches.override(path);
            if (patched != null) {
                return patched;
            }
        }
        return original.call(path);
    }

    @ModifyReturnValue(method = "readFile", at = @At("RETURN"), order = 500)
    private static String flywheel$patchedSource(String original, Path path) {
        String patched = ContractPatches.override(path);
        return patched != null ? patched : original;
    }
}
