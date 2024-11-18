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


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;


/**
 * Defines a custom request object for saving PAT into database.
 *
 * @author Juraj Molčan
 */
public record AccessTokenObject(
        @NotNull @Pattern(regexp = "^[a-zA-Z0-9]{52}$", message = "Personal access token must be a valid 52 character string") String pat,
        @NotNull @Pattern(regexp = "^[a-zA-Z0-9čČďĎéÉíÍľĽňŇóÓôÔŕŔšŠťŤžŽúÚýÝäÄöÖüÜ]{1,50}$", message = "Name must be a valid combination of latin and slovak characters up to 50 symbols") String username,
        @NotNull @Pattern(regexp = "^[a-zA-Z0-9]{1,50}$", message = "Organization must be a valid combination of latin characters up to 50 symbols") String organization) {

    @JsonCreator
    public AccessTokenObject(@JsonProperty(value = "pat") String pat,
                             @JsonProperty(value = "username", required = true) String username,
                             @JsonProperty(value = "organization", required = true) String organization) {
        this.pat = pat;
        this.username = username;
        this.organization = organization;
    }

}
