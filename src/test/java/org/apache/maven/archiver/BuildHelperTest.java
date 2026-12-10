/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.maven.archiver;

import org.apache.maven.model.Build;
import org.apache.maven.model.Model;
import org.apache.maven.model.Plugin;
import org.apache.maven.project.MavenProject;
import org.codehaus.plexus.util.xml.Xpp3Dom;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BuildHelperTest {

    @Test
    void releaseFromCompilerConfiguration() {
        MavenProject project = project(compiler("release", "17"));
        project.getProperties().setProperty("maven.compiler.release", "11");

        assertThat(BuildHelper.discoverJavaRelease(project)).isEqualTo("17");
    }

    @Test
    void targetFromCompilerConfiguration() {
        assertThat(BuildHelper.discoverJavaRelease(project(compiler("target", "1.8"))))
                .isEqualTo("8");
    }

    @Test
    void releaseFromPropertyWithoutConfiguration() {
        MavenProject project = project(new Plugin());
        project.getProperties().setProperty("maven.compiler.release", "21");

        assertThat(BuildHelper.discoverJavaRelease(project)).isEqualTo("21");
    }

    @Test
    void nothingConfigured() {
        assertThat(BuildHelper.discoverJavaRelease(project(null))).isNull();
    }

    private static Plugin compiler(String parameter, String value) {
        Xpp3Dom child = new Xpp3Dom(parameter);
        child.setValue(value);
        Xpp3Dom configuration = new Xpp3Dom("configuration");
        configuration.addChild(child);
        Plugin plugin = new Plugin();
        plugin.setConfiguration(configuration);
        return plugin;
    }

    private static MavenProject project(Plugin compiler) {
        Model model = new Model();
        model.setBuild(new Build());
        if (compiler != null) {
            compiler.setGroupId("org.apache.maven.plugins");
            compiler.setArtifactId("maven-compiler-plugin");
            model.getBuild().addPlugin(compiler);
        }
        return new MavenProject(model);
    }
}
