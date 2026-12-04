package org.jqassistant.plugin.jee;

import java.io.File;

import com.buschmais.jqassistant.core.scanner.api.Scanner;
import com.buschmais.jqassistant.core.test.plugin.AbstractPluginIT;
import com.buschmais.jqassistant.plugin.common.api.scanner.filesystem.LocalFileResource;
import com.buschmais.jqassistant.plugin.java.api.scanner.ArtifactScopedTypeResolver;
import com.buschmais.jqassistant.plugin.java.api.scanner.TypeResolver;

import org.jqassistant.plugin.jee.api.model.ApplicationXmlDescriptor;
import org.jqassistant.plugin.jee.api.model.WebApplicationArchiveDescriptor;
import org.jqassistant.plugin.jee.api.model.WebXmlDescriptor;
import org.junit.jupiter.api.Test;

import static com.buschmais.jqassistant.core.scanner.api.DefaultScope.NONE;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Contains integration tests for JEE XML descriptors.
 */
class XmlDescriptorScannerPluginIT extends AbstractPluginIT {

    /**
     * Verify scanning of web.xml descriptors.
     */
    @Test
    void webXml() {
        store.beginTransaction();
        WebApplicationArchiveDescriptor warDescriptor = store.create(WebApplicationArchiveDescriptor.class);
        Scanner scanner = getScanner();
        scanner.getContext()
                .push(TypeResolver.class, new ArtifactScopedTypeResolver(warDescriptor));
        store.commitTransaction();
        File webXml = new File(getClassesDirectory(XmlDescriptorScannerPluginIT.class), "jee/WEB-INF/web.xml");

        WebXmlDescriptor descriptor = scanner.scan(new LocalFileResource(webXml), "/WEB-INF/web.xml", NONE);

        store.beginTransaction();
        assertThat(descriptor.getVersion(), equalTo("3.0"));
        scanner.getContext()
                .pop(TypeResolver.class);
        store.commitTransaction();
    }

    /**
     * Verify scanning of application.xml descriptors.
     */
    @Test
    void applicationXml() {
        File webXml = new File(getClassesDirectory(), "jee/META-INF/application.xml");
        Scanner scanner = getScanner();

        ApplicationXmlDescriptor descriptor = scanner.scan(new LocalFileResource(webXml), "/META-INF/application.xml", NONE);

        store.beginTransaction();
        assertThat(descriptor.getVersion(), equalTo("6"));
        store.commitTransaction();
    }

}
