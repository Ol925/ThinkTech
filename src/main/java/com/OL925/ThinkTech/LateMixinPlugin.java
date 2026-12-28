package com.OL925.ThinkTech;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;

@LateMixin
public class LateMixinPlugin implements ILateMixinLoader {

    @Override
    public String getMixinConfig() {
        return "mixins.thinktech.late.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedMods) {
        return Collections.singletonList("MixinOreMixes");
    }
}
