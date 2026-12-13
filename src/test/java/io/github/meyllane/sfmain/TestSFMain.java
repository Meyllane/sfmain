package io.github.meyllane.sfmain;

import io.github.meyllane.sfmain.application.managers.ResourceSpotHighlightManager;
import org.hibernate.SessionFactory;

public class TestSFMain extends SFMain {
    @Override
    protected ResourceSpotHighlightManager createRSHManager() {
        return null;
    }

    public SessionFactory getSessionFactory() {
        return this.sessionFactory;
    }
}
