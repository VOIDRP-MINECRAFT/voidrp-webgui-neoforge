package land.webgui.mixin;

import land.webgui.WebGUIMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Mixin(targets = "com.cinemamod.mcef.CefUtil", remap = false)
public class CefUtilMixin {

    /**
     * Chromium reads its switches from CefApp.getInstance (CefApp.startup ignores them on Windows).
     * With the menu open the whole game window went black for a frame whenever the page repainted,
     * while the frame the game handed over was correct (1.3.5 pixel checks): Chromium's own GPU work
     * on the same video card spoils the window's presentation. Chromium draws on the CPU instead;
     * SwiftShader keeps WebGL (the 3D skin in the menu) working without the GPU.
     */
    @ModifyArg(
            method = "init",
            at = @At(value = "INVOKE",
                     target = "Lorg/cef/CefApp;getInstance([Ljava/lang/String;Lorg/cef/CefSettings;)Lorg/cef/CefApp;",
                     remap = false),
            index = 0,
            remap = false,
            require = 0
    )
    private static String[] webgui$chromiumSwitches(String[] original) {
        List<String> args = new ArrayList<>(Arrays.asList(original));
        args.add("--disable-gpu");
        args.add("--disable-gpu-compositing");
        args.add("--enable-unsafe-swiftshader");
        WebGUIMod.LOGGER.info("[WebGUI] Chromium switches: {}", args);
        return args.toArray(new String[0]);
    }
}
