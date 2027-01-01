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

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;

import org.apache.maven.project.MavenProject;
import org.codehaus.plexus.archiver.Archiver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class PomPropertiesUtilTest {

    private static final FileTime OLD = FileTime.fromMillis(1_000_000_000_000L);

    @TempDir
    Path tempDir;

    private MavenProject project;

    private File pomProperties;

    @BeforeEach
    void setUp() {
        project = new MavenProject();
        project.setGroupId("org.example");
        project.setArtifactId("demo");
        project.setVersion("1.0");
        pomProperties = tempDir.resolve("sub/pom.properties").toFile();
    }

    @Test
    void writesSortedPropertiesWithoutComments() throws IOException {
        create();

        String ls = System.lineSeparator();
        assertThat(new String(Files.readAllBytes(pomProperties.toPath()), StandardCharsets.ISO_8859_1))
                .isEqualTo("artifactId=demo" + ls + "groupId=org.example" + ls + "version=1.0" + ls);
    }

    @Test
    void leavesUnchangedFileUntouched() throws IOException {
        create();
        Files.setLastModifiedTime(pomProperties.toPath(), OLD);

        create();

        assertThat(Files.getLastModifiedTime(pomProperties.toPath())).isEqualTo(OLD);
    }

    @Test
    void rewritesChangedFile() throws IOException {
        create();
        Files.setLastModifiedTime(pomProperties.toPath(), OLD);
        project.setVersion("2.0");

        create();

        assertThat(Files.getLastModifiedTime(pomProperties.toPath())).isNotEqualTo(OLD);
        assertThat(new String(Files.readAllBytes(pomProperties.toPath()), StandardCharsets.ISO_8859_1))
                .contains("version=2.0" + System.lineSeparator());
    }

    private void create() throws IOException {
        new PomPropertiesUtil().createPomProperties(project, mock(Archiver.class), null, pomProperties, false);
    }
}
