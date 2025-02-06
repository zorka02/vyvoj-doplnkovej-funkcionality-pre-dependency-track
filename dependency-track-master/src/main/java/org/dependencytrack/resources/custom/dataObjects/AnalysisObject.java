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

public record AnalysisObject
        (
        String title,
        @Pattern(regexp = "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$", message = "The project must be a valid 36 character UUID") String projectUUID,
        @NotNull @Pattern(regexp = "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$", message = "The component must be a valid 36 character UUID") String component,
        @NotNull @Pattern(regexp = "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$", message = "The vulnerability must be a valid 36 character UUID") String vulnerability,
        @NotNull@JsonDeserialize(using = TrimmedStringDeserializer.class) @Pattern(regexp = RegexSequence.Definition.PRINTABLE_CHARS_PLUS, message = "The analysis may only contain printable characters") String analysisDetails,
        @NotNull @JsonDeserialize(using = TrimmedStringDeserializer.class) @Pattern(regexp = RegexSequence.Definition.PRINTABLE_CHARS_PLUS, message = "The comment may only contain printable characters") String comment,
        @NotNull String description,
        @NotNull String severity,
        String username,
    
        String priority,
        String size,
        @Pattern(regexp = "^[a-zA-Z:]+", message = "Prefix must only contain english characters and or :") String prefix,
        @Pattern(regexp = "^[a-zA-Z]+(,[a-zA-Z]+)*", message = "Tags must only contain english characters and commas") String tags,
        String baseScore,
        String componentVersion,

        String cvssV3Vector,
        String workItemName
) {


    @JsonCreator
    public AnalysisObject(

            // Default fields
            @JsonProperty(value = "title") String title,
            @JsonProperty(value = "projectUUID", required = true) String projectUUID,
            @JsonProperty(value = "component", required = true) String component,
            @JsonProperty(value = "vulnerability", required = true) String vulnerability,
            @JsonProperty(value = "analysisDetails", required = true) String analysisDetails,
            @JsonProperty(value = "comment", required = true) String comment,
            @JsonProperty(value = "description", required = true) String description,
            @JsonProperty(value = "severity", required = true) String severity,
            @JsonProperty(value = "username") String username,

            // Fields in new AzureDevops
            @JsonProperty(value = "priority") String priority,
            @JsonProperty(value = "size") String size,
            @JsonProperty(value = "prefix") String prefix,
            @JsonProperty(value = "tags") String tags,
            @JsonProperty(value = "baseScore") String baseScore,
            @JsonProperty(value = "componentVersion") String componentVersion,

            @JsonProperty(value = "cvssV3Vector") String cvssV3Vector,
            @JsonProperty(value = "workItemName") String workItemName


    ) {

        this.title = title;
        this.projectUUID = projectUUID;
        this.component = component;
        this.vulnerability = vulnerability;
        this.analysisDetails = analysisDetails;
        this.description = description;
        this.comment = comment;
        this.severity = severity;

        this.priority = priority;
        this.size = size;
        this.prefix = prefix;
        this.tags = tags;
        this.baseScore = baseScore;
        this.componentVersion = componentVersion;

        this.cvssV3Vector = cvssV3Vector;
        this.workItemName = workItemName;
        this.username = username;

    }
}
