package io.github.meyllane.sfmain;

import io.github.meyllane.sfmain.application.managers.ResourceSpotHighlightManager;

public class TestSFMain extends SFMain {
    @Override
    protected ResourceSpotHighlightManager createRSHManager() {
        return null;
    }
}
