/*
 * This file is part of Dependency-Track.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * SPDX-License-Identifier: Apache-2.0
 * Copyright (c) OWASP Foundation. All Rights Reserved.
 */
package org.dependencytrack.resources.custom.dataObjects;

import alpine.common.validation.RegexSequence;
import alpine.server.json.TrimmedStringDeserializer;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;


/**
 * Defines a custom request object for sending analysis to Azure Devops.
 *
 * @author Juraj Molčan
 */
//TODO: Change the requirements for valid project,component and vulnerability regex.
public record AnalysisObject(
        @Pattern(regexp = "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$", message = "The project must be a valid 36 character UUID") String projectUUID,
        @NotNull @Pattern(regexp = "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$", message = "The component must be a valid 36 character UUID") String component,
        @NotNull @Pattern(regexp = "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$", message = "The vulnerability must be a valid 36 character UUID") String vulnerability,
        @JsonDeserialize(using = TrimmedStringDeserializer.class) @Pattern(regexp = RegexSequence.Definition.PRINTABLE_CHARS_PLUS, message = "The comment may only contain printable characters") String analysisDetails,
        @JsonDeserialize(using = TrimmedStringDeserializer.class) @Pattern(regexp = RegexSequence.Definition.PRINTABLE_CHARS_PLUS, message = "The comment may only contain printable characters") String comment,
        String severity,
        String username,
        String priority,
        String size,
        String prefix,
        String cvssV3Vector) {


    @JsonCreator
    public AnalysisObject(@JsonProperty(value = "projectUUID") String projectUUID,
                          @JsonProperty(value = "component", required = true) String component,
                          @JsonProperty(value = "vulnerability", required = true) String vulnerability,
                          @JsonProperty(value = "analysisDetails") String analysisDetails,
                          @JsonProperty(value = "comment") String comment,
                          @JsonProperty(value = "severity") String severity,
                          @JsonProperty(value = "username") String username,
                          @JsonProperty(value = "priority") String priority,
                          @JsonProperty(value = "size") String size,
                          @JsonProperty(value = "prefix") String prefix,
                          @JsonProperty(value = "cvssV3Vector") String cvssV3Vector) {
        this.projectUUID = projectUUID;
        this.component = component;
        this.vulnerability = vulnerability;
        this.analysisDetails = analysisDetails;
        this.comment = comment;
        this.severity = severity;
        this.username = username;
        this.priority = priority;
        this.size = size;
        this.prefix = prefix;
        this.cvssV3Vector = cvssV3Vector;
    }
}
