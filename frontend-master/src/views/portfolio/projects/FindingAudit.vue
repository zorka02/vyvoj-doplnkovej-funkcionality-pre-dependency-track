<template>
  <div>
    <b-row class="expanded-row">
      <b-col sm="6">
        <div
          v-if="
            finding.vulnerability.aliases &&
            finding.vulnerability.aliases.length > 0
          "
        >
          <label>Aliases</label>
          <b-card class="font-weight-bold">
            <b-card-text>
              <span
                v-for="alias in resolveVulnAliases(
                  finding.vulnerability.aliases,
                  finding.vulnerability.source,
                )"
                :key="alias.vulnId"
              >
                <b-link
                  style="margin-right: 1rem"
                  :href="
                    '/vulnerabilities/' + alias.source + '/' + alias.vulnId
                  "
                  >{{ alias.vulnId }}</b-link
                >
              </span>
            </b-card-text>
          </b-card>
        </div>
        <b-form-group
          v-if="finding.vulnerability.title"
          id="fieldset-1"
          :label="this.$t('message.title')"
          label-for="input-1"
        >
          <b-form-input
            id="input-1"
            :value="finding.vulnerability.title"
            class="form-control disabled"
            readonly
            trim
          />
        </b-form-group>
        <b-form-group
          v-if="finding.vulnerability.subtitle"
          id="fieldset-2"
          :label="this.$t('message.subtitle')"
          label-for="input-2"
        >
          <b-form-input
            id="input-2"
            :value="finding.vulnerability.subtitle"
            class="form-control disabled"
            readonly
            trim
          />
        </b-form-group>

        <b-row>
          <b-col sm="5">
            <b-input-group-form-input
              id="prefix-input"
              input-group-size="mb-3"
              type="text"
              v-model="prefix"
              lazy="true"
              autofocus="false"
              :label="$t('message.prefix')"
              :state="null"
              required="true"
            />
          </b-col>
          <b-col sm="7">
            <b-input-group-form-input
              id="title-input"
              input-group-size="mb-3"
              type="text"
              v-model="title"
              lazy="true"
              required="true"
              feedback="true"
              autofocus="false"
              :label="$t('message.title')"
              :state="null"
            />
          </b-col>
        </b-row>
        <div style="margin-bottom: 1rem">
          <label for="tags-azure"> Tags </label>
          <b-form-tags
            v-model="tagsValue"
            feedback="true"
            input-id="tags-azure"
            @input="validateTags"
          >
          </b-form-tags>
        </div>

        <b-form-group
          v-if="finding.vulnerability.description"
          id="fieldset-3"
          :label="this.$t('message.description')"
          label-for="input-3"
        >
          <b-form-textarea
            id="input-3"
            :value="finding.vulnerability.description"
            rows="7"
            class="form-control disabled"
            readonly
            trim
          />
        </b-form-group>
        <b-form-group
          v-if="finding.vulnerability.recommendation"
          id="fieldset-4"
          :label="this.$t('message.recommendation')"
          label-for="input-4"
        >
          <b-form-textarea
            id="input-4"
            :value="finding.vulnerability.recommendation"
            rows="7"
            class="form-control disabled"
            readonly
            trim
          />
        </b-form-group>
        <b-form-group
          v-if="finding.vulnerability.cvssV2Vector"
          id="fieldset-5"
          :label="this.$t('message.cvss_v2_vector')"
          label-for="input-5"
        >
          <b-form-input
            id="input-5"
            :value="finding.vulnerability.cvssV2Vector"
            class="form-control disabled"
            readonly
            trim
          />
        </b-form-group>
        <b-form-group
          v-if="finding.vulnerability.cvssV3Vector"
          id="fieldset-6"
          :label="this.$t('message.cvss_v3_vector')"
          label-for="input-6"
        >
          <b-form-input
            id="input-6"
            :value="finding.vulnerability.cvssV3Vector"
            class="form-control disabled"
            readonly
            trim
          />
        </b-form-group>

        <b-form-group
          v-if="finding.vulnerability.description"
          id="fieldset-3"
          :label="this.$t('message.custom_severity_assessment')"
          label-for="input-3"
        >
          <b-row
            style="
              background-color: #122030;
              border: 0.5px solid black;
              border-radius: 4px;
              padding-top: 20px;
              padding-bottom: 12px;
              padding-left: 2px;
              padding-right: 2px;
              margin: 0;
              align-items: center;
            "
          >
            <b-col class="text-center">
              <vue-easy-pie-chart
                :bar-color="baseColor"
                :track-color="recessedColor"
                :scale-color="primaryColor"
                line-cap="butt"
                :line-width="5"
                :scale-length="5"
                :percent="baseScore * 10"
                :size="90"
                :animate="true"
              >
                {{ baseScore ? baseScore.toFixed(1) : '0.0' }}
              </vue-easy-pie-chart>
              <h6>{{ $t('message.cvss_base_score_short') }}</h6>
            </b-col>
            <b-col class="text-center">
              <vue-easy-pie-chart
                :bar-color="primaryColor"
                :track-color="recessedColor"
                :scale-color="primaryColor"
                line-cap="butt"
                :line-width="5"
                :scale-length="5"
                :percent="impactSubScore * 10"
                :size="90"
                :animate="true"
              >
                {{ impactSubScore ? impactSubScore.toFixed(1) : '0.0' }}
              </vue-easy-pie-chart>
              <h6>{{ $t('message.cvss_impact') }}</h6>
            </b-col>
            <b-col class="text-center">
              <vue-easy-pie-chart
                :bar-color="primaryColor"
                :track-color="recessedColor"
                :scale-color="primaryColor"
                line-cap="butt"
                :line-width="5"
                :scale-length="5"
                :percent="exploitabilitySubScore * 10"
                :size="90"
                :animate="true"
              >
                {{
                  exploitabilitySubScore
                    ? exploitabilitySubScore.toFixed(1)
                    : '0.0'
                }}
              </vue-easy-pie-chart>
              <h6>{{ $t('message.cvss_exploitability') }}</h6>
            </b-col>
          </b-row>
          <b-row
            style="
              background-color: #0d1a27;
              border: 0.2px solid black;
              border-radius: 4px;
              padding-top: 12px;
              padding-bottom: 12px;
              padding-left: 2px;
              padding-right: 2px;
              margin-top: 0;
              margin: 0;
              display: flex;
              align-items: start;
            "
          >
            <b-col class="text-left">
              <div>
                <div v-if="severity !== null">
                  <div style="height: 40px">
                    <div
                      class="text-center pull-left severity-bug-icon"
                      v-bind:style="{ background: severityColor }"
                    >
                      <i
                        class="fa fa-bug"
                        style="font-size: 20px; padding: 10px"
                        aria-hidden="true"
                      ></i>
                    </div>
                    <div class="text-center pull-left">
                      <div style="font-size: 20px; padding: 6px">
                        {{ severityLabel }}
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <div v-if="cvssV3Vector !== null && cvssV3Vector.length !== 0">
                <div
                  class="text-left"
                  style="padding-top: 1.5rem; font-size: 1rem"
                >
                  <span class="font-weight-bold">CVSSv3 Vector</span>:
                  {{ cvssV3Vector }}
                </div>
              </div>
            </b-col>
            <b-col class="pull-right text-right">
              <div>
                <b-link
                  class="font-weight-bold font-xs text-muted"
                  v-b-modal.calculateNewSeverityModal
                  >{{ $t('message.calculate_new_severity') }}
                  <i class="fa fa-angle-right font-lg"></i
                ></b-link>
              </div>
            </b-col>
          </b-row>
        </b-form-group>

        <b-form-group
          label="Assessment Link"
          label-for="assessment-link"
          style="width: 100%"
          v-if="assessmentLink != null && assessmentLink !== ''"
        >
          <div id="assessment-link">
            <a
              v-if="assessmentLink"
              :href="assessmentLink"
              target="_blank"
              rel="noopener"
            >
              {{ assessmentLink }}
            </a>
          </div>
        </b-form-group>

        <div class="pull-right">
          <b-button
            v-if="selectedAssessmentCreation === 'API'"
            variant="outline-primary"
            @click="createAssessment"
            style="margin-left: 1rem"
          >
            {{ $t('message.create_assessment_api') }}
            <img
              alt="GitHub logo"
              src="@/assets/img/azure_logo.png"
              width="25"
            />
          </b-button>
        </div>
        <div class="pull-right">
          <b-button
            v-if="selectedAssessmentCreation === 'URL'"
            variant="outline-primary"
            @click="openNewAzureWorkItem"
          >
            {{ $t('message.create_assessment_url') }}
            <img
              alt="GitHub logo"
              src="@/assets/img/azure_logo.png"
              width="25"
            />
          </b-button>
        </div>
      </b-col>
      <b-col sm="6">
        <b-form-group
          id="fieldset-7"
          :label="this.$t('message.audit_trail')"
          label-for="auditTrailField"
        >
          <b-form-textarea
            id="auditTrailField"
            v-model="auditTrail"
            rows="7"
            class="form-control disabled"
            readonly
            trim
          />
        </b-form-group>
        <b-form-group
          id="fieldset-8"
          v-if="this.isPermitted(this.PERMISSIONS.VULNERABILITY_ANALYSIS)"
          :label="this.$t('message.comment')"
          label-for="input-8"
        >
          <b-form-textarea
            id="input-8"
            v-model="comment"
            rows="4"
            class="form-control"
            trim
          />
          <div class="pull-right">
            <b-button size="sm" variant="outline-primary" @click="addComment"
              ><span class="fa fa-comment-o"></span>
              {{ this.$t('message.add_comment') }}
            </b-button>
          </div>
        </b-form-group>
        <b-form-group style="margin-bottom: 0">
          <b-row>
            <b-col sm="6">
              <b-input-group-form-input
                id="size-input"
                input-group-size="mb-3"
                type="number"
                v-model="size"
                lazy="true"
                autofocus="false"
                :label="this.$t('message.size')"
                :state="null"
                min="0"
                @change="handleSizeInput"
              />
            </b-col>
            <b-col>
              <b-form-group
                id="fieldset-9"
                :label="this.$t('message.priority')"
                label-for="input-9"
              >
                <b-form-select
                  v-model="priority"
                  :options="priorityChoices"
                  style="flex: 0 1 auto; width: auto"
                  v-b-tooltip.hover
                  :title="this.$t('message.priority')"
                />
              </b-form-group>
            </b-col>
          </b-row>
        </b-form-group>
        <b-form-group
          id="fieldset-9"
          v-if="this.isPermitted(this.PERMISSIONS.VULNERABILITY_ANALYSIS)"
          :label="this.$t('message.analysis')"
          label-for="input-9"
        >
          <b-input-group id="input-9">
            <b-form-select
              v-model="analysisState"
              :options="analysisChoices"
              @change="makeAnalysis"
              style="flex: 0 1 auto; width: auto; margin-right: 2rem"
              v-b-tooltip.hover
              :title="this.$t('message.analysis_tooltip')"
            />
            <bootstrap-toggle
              v-model="isSuppressed"
              :options="{
                on: this.$t('message.suppressed'),
                off: this.$t('message.suppress'),
                onstyle: 'warning',
                offstyle: 'outline-disabled',
              }"
              :disabled="analysisState === null"
            />
          </b-input-group>
        </b-form-group>
        <b-row v-if="this.isPermitted(this.PERMISSIONS.VULNERABILITY_ANALYSIS)">
          <b-col sm="6">
            <b-form-group
              id="fieldset-10"
              :label="this.$t('message.justification')"
              label-for="input-10"
            >
              <b-input-group id="input-10">
                <b-form-select
                  v-model="analysisJustification"
                  :options="justificationChoices"
                  @change="makeAnalysis"
                  :disabled="
                    analysisState === null || analysisState !== 'NOT_AFFECTED'
                  "
                  v-b-tooltip.hover
                  :title="$t('message.justification_tooltip')"
                />
              </b-input-group>
            </b-form-group>
          </b-col>
          <b-col sm="6">
            <b-form-group
              id="fieldset-11"
              :label="this.$t('message.response')"
              label-for="input-11"
            >
              <b-input-group id="input-11">
                <b-form-select
                  v-model="analysisResponse"
                  :options="responseChoices"
                  :disabled="analysisState === null"
                  @change="makeAnalysis"
                  v-b-tooltip.hover
                  :title="this.$t('message.response_tooltip')"
                />
              </b-input-group>
            </b-form-group>
          </b-col>
        </b-row>
        <b-form-group
          id="fieldset-12"
          v-if="this.isPermitted(this.PERMISSIONS.VIEW_VULNERABILITY)"
          :label="this.$t('message.details')"
          label-for="analysisDetailsField"
        >
          <b-form-textarea
            id="analysisDetailsField"
            v-model="analysisDetails"
            rows="7"
            class="form-control"
            :disabled="
              analysisState === null ||
              !this.isPermitted(this.PERMISSIONS.VULNERABILITY_ANALYSIS)
            "
            v-b-tooltip.hover
            :title="this.$t('message.analysis_details_tooltip')"
          />
          <div class="pull-right">
            <b-button
              v-if="this.isPermitted(this.PERMISSIONS.VULNERABILITY_ANALYSIS)"
              :disabled="analysisState === null"
              size="sm"
              variant="outline-primary"
              @click="makeAnalysis"
              ><span class="fa fa-comment-o"></span>
              {{ this.$t('message.update_details') }}
            </b-button>
          </div>
        </b-form-group>
      </b-col>
    </b-row>
    <calculate-new-severity-modal
      :vulnProp="this.vulnerability"
      ref="new_severity"
      @cvss-v3="handleCvssV3Vector"
    />
    <work-item-id-modal @work-item-updated="createAssessmentLinkWithUrl" />
    <u-r-l-size-exceeded-modal />
  </div>
</template>

<script>
import common from '@/shared/common';
import BootstrapToggle from 'vue-bootstrap-toggle';
import permissionsMixin from '@/mixins/permissionsMixin';
import globalVarsMixin from '@/mixins/globalVarsMixin';
import { getToken } from '@/shared/permissions';
import ProjectDependencyGraph from '@/views/portfolio/projects/ProjectDependencyGraph.vue';
import ProjectPolicyViolations from '@/views/portfolio/projects/ProjectPolicyViolations.vue';
import ProjectComponents from '@/views/portfolio/projects/ProjectComponents.vue';
import ProjectFindings from '@/views/portfolio/projects/ProjectFindings.vue';
import ProjectEpss from '@/views/portfolio/projects/ProjectEpss.vue';
import ProjectsAzureProjectSettings from '@/views/portfolio/projects/ProjectsAzureProjectSettings.vue';
import ProjectDashboard from '@/views/portfolio/projects/ProjectDashboard.vue';
import ProjectServices from '@/views/portfolio/projects/ProjectServices.vue';
import BInputGroupFormInput from '@/forms/BInputGroupFormInput.vue';

import CalculateNewSeverityModal from '@/views/portfolio/vulnerabilities/CalculateNewSeverityModal.vue';
import VulnerabilityDetailsModal from '@/views/portfolio/vulnerabilities/VulnerabilityDetailsModal.vue';
import EventBus from '@/shared/eventbus';
import VueEasyPieChart from 'vue-easy-pie-chart';
import { getStyle } from '@coreui/coreui/dist/js/coreui-utilities';
import WorkItemIdModal from '@/views/components/WorkItemIdModal.vue';
import URLSizeExceededModal from '@/views/components/URLSizeExceededModal.vue';

export default {
  props: {
    finding: Object,
    projectUuid: String,
  },
  data() {
    return {
      primaryColor: getStyle('--primary'),
      recessedColor: getStyle('--recessed'),
      criticalColor: getStyle('--severity-critical'),
      highColor: getStyle('--severity-high'),
      mediumColor: getStyle('--severity-medium'),
      lowColor: getStyle('--severity-low'),
      prefix: '',
      size: '0',
      auditTrail: null,
      comment: '',
      isSuppressed: !!this.finding?.analysis?.isSuppressed,
      priority: '',
      vulnerability: null,
      cvssV3Vector: '',
      baseScore: '',
      severity: '',
      exploitabilitySubScore: '',
      impactSubScore: '',
      selectedAssessmentCreation: '',
      tagsValue: [],
      assessmentLink: '',
      title: `Issue for vulnerability:  ${this.finding.vulnerability.vulnId}`,
      priorityChoices: [
        {
          value: '1',
          text: '1',
        },
        {
          value: '2',
          text: '2',
        },
        {
          value: '3',
          text: '3',
        },
        {
          value: '4',
          text: '4',
        },
      ],
      analysisChoices: [
        { value: 'NOT_SET', text: this.$t('message.not_set') },
        { value: 'EXPLOITABLE', text: this.$t('message.exploitable') },
        { value: 'IN_TRIAGE', text: this.$t('message.in_triage') },
        { value: 'RESOLVED', text: this.$t('message.resolved') },
        { value: 'FALSE_POSITIVE', text: this.$t('message.false_positive') },
        { value: 'NOT_AFFECTED', text: this.$t('message.not_affected') },
      ],
      justificationChoices: [
        { value: 'NOT_SET', text: this.$t('message.not_set') },
        {
          value: 'CODE_NOT_PRESENT',
          text: this.$t('message.code_not_present'),
        },
        {
          value: 'CODE_NOT_REACHABLE',
          text: this.$t('message.code_not_reachable'),
        },
        {
          value: 'REQUIRES_CONFIGURATION',
          text: this.$t('message.requires_configuration'),
        },
        {
          value: 'REQUIRES_DEPENDENCY',
          text: this.$t('message.requires_dependency'),
        },
        {
          value: 'REQUIRES_ENVIRONMENT',
          text: this.$t('message.requires_environment'),
        },
        {
          value: 'PROTECTED_BY_COMPILER',
          text: this.$t('message.protected_by_compiler'),
        },
        {
          value: 'PROTECTED_AT_RUNTIME',
          text: this.$t('message.protected_at_runtime'),
        },
        {
          value: 'PROTECTED_AT_PERIMETER',
          text: this.$t('message.protected_at_perimeter'),
        },
        {
          value: 'PROTECTED_BY_MITIGATING_CONTROL',
          text: this.$t('message.protected_by_mitigating_control'),
        },
      ],
      responseChoices: [
        { value: 'NOT_SET', text: this.$t('message.not_set') },
        { value: 'CAN_NOT_FIX', text: this.$t('message.can_not_fix') },
        { value: 'WILL_NOT_FIX', text: this.$t('message.will_not_fix') },
        { value: 'UPDATE', text: this.$t('message.update') },
        { value: 'ROLLBACK', text: this.$t('message.rollback') },
        {
          value: 'WORKAROUND_AVAILABLE',
          text: this.$t('message.workaround_available'),
        },
      ],
      analysisState: null,
      analysisJustification: null,
      analysisResponse: null,
      analysisDetails: '',
    };
  },
  watch: {
    isSuppressed: function (currentValue, oldValue) {
      if (oldValue != null) {
        this.callRestEndpoint(
          this.analysisState,
          this.analysisJustification,
          this.analysisResponse,
          null,
          null,
          currentValue,
        );
      }
    },
    $route() {
      this.getVulnerabilityObject();
    },
  },
  computed: {
    severityLabel() {
      switch (this.severity) {
        case 'CRITICAL':
          return this.$t('severity.critical');
        case 'HIGH':
          return this.$t('severity.high');
        case 'MEDIUM':
          return this.$t('severity.medium');
        case 'LOW':
          return this.$t('severity.low');
        case 'INFO':
          return this.$t('severity.info');
        default:
          return this.$t('severity.unassigned');
      }
    },
    severityColor() {
      switch (this.severity) {
        case 'CRITICAL':
          return this.criticalColor;
        case 'HIGH':
          return this.highColor;
        case 'MEDIUM':
          return this.mediumColor;
        case 'LOW':
          return this.lowColor;
        case 'INFO':
          return this.severityInfo;
        default:
          return this.severityUnassigned;
      }
    },
    baseColor() {
      if (this.baseScore >= 9.0) {
        return this.criticalColor;
      } else if (this.baseScore >= 7.0) {
        return this.highColor;
      } else if (this.baseScore >= 4.0) {
        return this.mediumColor;
      } else if (this.baseScore > 0) {
        return this.lowColor;
      } else {
        return this.primaryColor;
      }
    },
  },
  mixins: [permissionsMixin, globalVarsMixin],
  methods: {
    handleCvssV3Vector: function (value) {
      this.cvssV3Vector = value.cvssV3Vector;
      this.baseScore = value.baseScore;
      this.impactSubScore = value.impactSubScore;
      this.severity = value.severity;
      this.exploitabilitySubScore = value.exploitabilitySubScore;

      this.vulnerability.cvssV3Vector = value.cvssV3Vector;
      this.vulnerability.baseScore = value.baseScore;
      this.vulnerability.impactSubScore = value.impactSubScore;
      this.vulnerability.severity = value.severity;
      this.vulnerability.exploitabilitySubScore = value.exploitabilitySubScore;
    },
    resolveVulnAliases: function (aliases, vulnSource) {
      return common.resolveVulnAliases(
        vulnSource ? vulnSource : this.source,
        aliases,
      );
    },
    getAnalysis: function () {
      let queryString =
        '?project=' +
        this.projectUuid +
        '&component=' +
        this.finding.component.uuid +
        '&vulnerability=' +
        this.finding.vulnerability.uuid;
      let url = `${this.$api.BASE_URL}/${this.$api.URL_ANALYSIS}` + queryString;
      this.axios
        .get(url, {
          validateStatus: (status) => status === 200 || status === 404,
        })
        .then((response) => {
          this.updateAnalysisData(response.data);
        });
    },
    updateAnalysisData: function (analysis) {
      if (Object.prototype.hasOwnProperty.call(analysis, 'analysisComments')) {
        let trail = '';
        for (let i = 0; i < analysis.analysisComments.length; i++) {
          if (
            Object.prototype.hasOwnProperty.call(
              analysis.analysisComments[i],
              'commenter',
            )
          ) {
            trail += analysis.analysisComments[i].commenter + ' - ';
          }
          trail += common.formatTimestamp(
            analysis.analysisComments[i].timestamp,
            true,
          );
          trail += '\n';
          trail += analysis.analysisComments[i].comment;
          trail += '\n\n';
        }
        this.auditTrail = trail;
      }
      if (Object.prototype.hasOwnProperty.call(analysis, 'analysisState')) {
        this.analysisState = analysis.analysisState;
      }
      if (
        Object.prototype.hasOwnProperty.call(analysis, 'analysisJustification')
      ) {
        this.analysisJustification = analysis.analysisJustification;
      }
      if (Object.prototype.hasOwnProperty.call(analysis, 'analysisResponse')) {
        this.analysisResponse = analysis.analysisResponse;
      }
      if (Object.prototype.hasOwnProperty.call(analysis, 'analysisDetails')) {
        this.analysisDetails = analysis.analysisDetails;
      }
      if (Object.prototype.hasOwnProperty.call(analysis, 'isSuppressed')) {
        this.isSuppressed = analysis.isSuppressed;
      } else {
        this.isSuppressed = false;
      }
    },
    makeAnalysis: function () {
      this.callRestEndpoint(
        this.analysisState,
        this.analysisJustification,
        this.analysisResponse,
        this.analysisDetails,
        null,
        null,
      );
    },
    addComment: function () {
      if (this.comment != null) {
        this.callRestEndpoint(
          this.analysisState,
          this.analysisJustification,
          this.analysisResponse,
          this.analysisDetails,
          this.comment,
          null,
        );
      }
      this.comment = null;
    },
    callRestEndpoint: function (
      analysisState,
      analysisJustification,
      analysisResponse,
      analysisDetails,
      comment,
      isSuppressed,
    ) {
      let url = `${this.$api.BASE_URL}/${this.$api.URL_ANALYSIS}`;
      this.axios
        .put(url, {
          project: this.projectUuid,
          component: this.finding.component.uuid,
          vulnerability: this.finding.vulnerability.uuid,
          analysisState: analysisState,
          analysisJustification: analysisJustification,
          analysisResponse: analysisResponse,
          analysisDetails: analysisDetails,
          comment: comment,
          isSuppressed: isSuppressed,
        })
        .then((response) => {
          this.$toastr.s(this.$t('message.updated'));
          this.updateAnalysisData(response.data);
        })
        .catch(() => {
          this.$toastr.w(this.$t('condition.unsuccessful_action'));
        });
    },
    getVulnerabilityObject: async function () {
      let url = `${this.$api.BASE_URL}/${this.$api.URL_VULNERABILITY}/source/${this.finding.vulnerability.source}/vuln/${this.finding.vulnerability.vulnId}`;
      this.axios.get(url).then((response) => {
        this.vulnerability = response.data;
        this.loadCvssv3Vector();
      });
    },
    handleSizeInput: function (event) {
      if (Number(event) < 0) {
        this.size = '0';
      }
    },
    openLink() {
      if (this.assessmentLink) {
        window.open(this.assessmentLink, '_blank');
      }
    },
    createAssessmentLinkWithUrl: async function (value) {
      let url = `${this.$api.BASE_URL}/${this.$api.URL_GET_AZURE_PROJECT_INFO}/${this.projectUuid}`;
      const jwt = getToken();

      let response, responseData;
      try {
        response = await this.axios.post(url, {
          headers: {
            Authorization: `Bearer ${jwt}`,
          },
        });
        responseData = await response.data;
      } catch (error) {
        if (error.response && error.response.data) {
          const errorMessage = error.response.data;

          this.$toastr.w(
            errorMessage || this.$t('condition.unsuccessful_action'),
          );
        } else {
          this.$toastr.w(this.$t('condition.unsuccessful_action'));
        }
        return;
      }

      let organizationName = responseData.organization;
      let projectName = responseData.azureAlias;

      this.assessmentLink = `https://dev.azure.com/${organizationName}/${projectName}/_workitems/edit/${value.workItemId}/`;

      url = `${this.$api.BASE_URL}/${this.$api.URL_SAVE_WORK_ITEM_LINK}`;
      try {
        response = await this.axios.post(
          url,
          {
            projectUUID: this.projectUuid,
            component: this.finding.component.name,
            vulnerability: this.finding.vulnerability.vulnId,
            cvss_vector: this.cvssV3Vector || '',
            azure_url: this.assessmentLink,
          },
          {
            headers: {
              Authorization: `Bearer ${jwt}`,
            },
          },
        );

        this.assessmentAuditTrailCreation();
      } catch (error) {
        if (error.response && error.response.data) {
          const errorMessage = error.response.data;

          this.$toastr.w(
            errorMessage || this.$t('condition.unsuccessful_action'),
          );
        } else {
          this.$toastr.w(this.$t('condition.unsuccessful_action'));
        }
      }
    },
    loadAssessmentLink: function () {
      let url = `${this.$api.BASE_URL}/${this.$api.URL_GET_AZURE_WORK_ITEM_LINK}`;
      const jwt = getToken();

      this.axios
        .post(
          url,
          {
            projectUUID: this.projectUuid,
            component: this.finding.component.name,
            vulnerability: this.finding.vulnerability.vulnId,
          },
          {
            headers: {
              Authorization: `Bearer ${jwt}`,
            },
          },
        )
        .then((response) => {
          this.assessmentLink = response.data || '';
        })
        .catch((error) => {
          if (error.response && error.response.data) {
            const errorMessage = error.response.data;
            this.$toastr.w(
              errorMessage || this.$t('condition.unsuccessful_action'),
            );
          } else {
            this.$toastr.w(this.$t('condition.unsuccessful_action'));
          }
        });
    },
    loadAzureSettings: function () {
      let url = `${this.$api.BASE_URL}/${this.$api.URL_GET_AZURE_PROJECT_INFO}/${this.projectUuid}`;
      const jwt = getToken();

      this.axios
        .post(
          url,
          {
            UUID: this.projectUuid,
          },
          {
            headers: {
              Authorization: `Bearer ${jwt}`,
            },
          },
        )
        .then((response) => {
          const data = response.data;
          this.selectedAssessmentCreation = data.useApi ? 'API' : 'URL';
          this.prefix = data.prefix;
          this.tagsValue = data.tags.split(',');
        })
        .catch((error) => {
          if (error.response && error.response.data) {
            const errorMessage = error.response.data;
            this.$toastr.w(
              errorMessage || this.$t('condition.unsuccessful_action'),
            );
          } else {
            this.$toastr.w(this.$t('condition.unsuccessful_action'));
          }
        });
    },
    loadCvssv3Vector: function () {
      let url = `${this.$api.BASE_URL}/${this.$api.URL_GET_AZURE_WORK_ITEM_CVSS}`;
      const jwt = getToken();

      this.axios
        .post(
          url,
          {
            projectUUID: this.projectUuid,
            component: this.finding.component.name,
            vulnerability: this.finding.vulnerability.vulnId,
          },
          {
            headers: {
              Authorization: `Bearer ${jwt}`,
            },
          },
        )
        .then((response) => {
          console.log(this.vulnerability);
          this.cvssV3Vector = response.data || this.vulnerability.cvssV3Vector;
          this.vulnerability.cvssV3Vector = this.cvssV3Vector;
          this.$nextTick(() => {
            if (this.cvssV3Vector) {
              this.$refs.new_severity.retrieveCvssV3Score(
                this.cvssV3Vector,
                () => {
                  this.$refs.new_severity.passCvssScore(this.cvssV3Vector);
                },
              );
            }
          });

          console.log({
            projectUUID: this.projectUuid,
            component: this.finding.component.name,
            vulnerability: this.finding.vulnerability.vulnId,
            analysisDetails: this.analysisDetails,
            comment: this.comment,
            title: this.title,
            description: this.finding.vulnerability.description,
            severity: this.severity || this.vulnerability.severity,
            username: this.currentUser.username,
            priority: this.priority,
            size: this.size,
            prefix: this.prefix,
            tags: this.tagsValue.join(','),
            baseScore: this.baseScore || 5,
            componentVersion: this.finding.component.version,
            cvssV3Vector: this.vulnerability.cvssV3Vector || '',
          });
        })
        .catch((error) => {
          console.log(error);
          if (error.response && error.response.data) {
            const errorMessage = error.response.data;
            this.$toastr.w(
              errorMessage || this.$t('condition.unsuccessful_action'),
            );
          } else {
            this.$toastr.w(this.$t('condition.unsuccessful_action'));
          }
        });
    },
    openNewAzureWorkItem: async function () {
      let url = `${this.$api.BASE_URL}/${this.$api.URL_GET_AZURE_PROJECT_INFO}/${this.projectUuid}`;
      const jwt = getToken();

      let response, responseData;
      try {
        response = await this.axios.post(url, {
          headers: {
            Authorization: `Bearer ${jwt}`,
          },
        });
        responseData = await response.data;
      } catch (error) {
        if (error.response && error.response.data) {
          const errorMessage = error.response.data;

          this.$toastr.w(
            errorMessage || this.$t('condition.unsuccessful_action'),
          );
        } else {
          this.$toastr.w(this.$t('condition.unsuccessful_action'));
        }
        return;
      }

      let organizationName = responseData.organization;
      let projectName = responseData.azureAlias;
      let baseURL = responseData.baseURL || 'dev.azure.com';

      if (!organizationName || !projectName) {
        this.$toastr.w(this.$t('organization_or_project_missing'));
        return;
      }

      let severity;

      if (
        this.vulnerability.severity === 'CRITICAL' ||
        this.severity === 'CRITICAL'
      ) {
        severity = '1 - Critical';
      } else if (
        this.vulnerability.severity === 'HIGH' ||
        this.severity === 'HIGH'
      ) {
        severity = '2 - High';
      } else if (
        this.vulnerability.severity === 'MEDIUM' ||
        this.severity === 'MEDIUM'
      ) {
        severity = '3 - Medium';
      } else if (
        this.vulnerability.severity === 'LOW' ||
        this.severity === 'LOW'
      ) {
        severity = '4 - Low';
      } else if (
        this.vulnerability.severity === 'UNASSIGNED' ||
        this.severity === 'UNASSIGNED'
      ) {
        severity = '5 - Unassigned';
      }

      let pageUrl = window.location.href;
      const moment = require('moment-timezone');

      let time = `<div>${moment.utc().format('DD.MM.YYYY HH:mm')} UTC</div>`;
      let comment = `<br><br>This work item has been created from Dependency Track at address ${pageUrl}`;

      const fields = {
        '[System.Title]': `${this.prefix} : ${this.title}`,
        '[System.Description]': this.finding.vulnerability.description,
        '[Microsoft.VSTS.Common.Severity]': severity,
        '[Microsoft.VSTS.Scheduling.Size]': this.size,
        '[Microsoft.VSTS.Common.Priority]': this.priority,
        //  '[Custom.SeverityDT]': severity,
        '[System.Tags]': this.tagsValue.join(';'),
        '[Custom.BUG_ANALYSIS]': time + this.comment + comment,
        '[Custom.DetailsDT]': this.analysisDetails,
        '[Custom.CVSSVECTOR]': (this.cvssV3Vector =
          this.cvssV3Vector || this.vulnerability.cvssV3Vector),
        // '[Custom.REPRO_STEPS]': createReproStepsTable(
        //   this.projectUuid,
        //   this.finding.component.name,
        //   this.finding.component.version,
        //   this.finding.vulnerability.vulnId,
        //   'base score',
        //   'investigation',
        // ),
      };
      baseURL = baseURL.trim().replace(/^https:\/\//, '');
      url = `https://${baseURL}/${organizationName}/${projectName}/_workItems/create/BUG_DT`;

      const queryParams = new URLSearchParams(fields).toString();
      const completeUrl = `${url}?${queryParams}`;

      const stringSize = new Blob([completeUrl]).size;

      if (stringSize > 3072) {
        this.$root.$emit('bv::show::modal', 'urlSizeExceededModal');
        return;
      }

      window.open(completeUrl, '_blank');

      this.$root.$emit('bv::show::modal', 'workItemIdModal');
    },
    createAssessment: async function () {
      let url = `${this.$api.BASE_URL}/${this.$api.URL_CREATE_ASSESSMENT}`;

      const jwt = getToken();

      let pageUrl = window.location.href;
      console.log(pageUrl);
      let comment = `<br><br>This work item has been created from Dependency Track at address ${pageUrl}`;

      console.log({
        projectUUID: this.projectUuid,
        component: this.finding.component.name,
        vulnerability: this.finding.vulnerability.vulnId,
        analysisDetails: this.analysisDetails || '',
        comment: this.comment + comment || comment,
        title: this.title || '',
        description: this.finding.vulnerability.description,
        severity: this.severity || this.vulnerability.severity,
        username: this.currentUser.username,
        priority: this.priority || '1',
        size: this.size || 0,
        prefix: this.prefix || '',
        tags: this.tagsValue.join(','),
        baseScore: this.baseScore,
        componentVersion: this.finding.component.version || '',
        cvssV3Vector: this.vulnerability.cvssV3Vector || '',
      });

      try {
        await this.axios.post(
          url,
          {
            projectUUID: this.projectUuid,
            component: this.finding.component.name,
            vulnerability: this.finding.vulnerability.vulnId,
            analysisDetails: this.analysisDetails || '',
            comment: this.comment + comment || comment,
            title: this.title || '',
            description: this.finding.vulnerability.description,
            severity: this.severity || this.vulnerability.severity,
            username: this.currentUser.username,
            priority: this.priority || '1',
            size: this.size || 0,
            prefix: this.prefix || '',
            tags: this.tagsValue.join(','),
            baseScore: this.baseScore || '',
            componentVersion: this.finding.component.version || '',
            cvssV3Vector: this.vulnerability.cvssV3Vector || '',
          },
          {
            headers: {
              Authorization: `Bearer ${jwt}`,
            },
          },
        );

        this.assessmentAuditTrailCreation();
        this.loadAssessmentLink();
      } catch (error) {
        console.log(error);
        if (error.response && error.response.data) {
          const errorMessage = error.response.data;

          this.$toastr.w(
            errorMessage || this.$t('condition.unsuccessful_action'),
          );
        } else {
          this.$toastr.w(this.$t('condition.unsuccessful_action'));
        }
      }
    },
    assessmentAuditTrailCreation: function () {
      this.callRestEndpoint(
        this.analysisState,
        this.analysisJustification,
        this.analysisResponse,
        this.analysisDetails,
        'Assessment was created',
        null,
      );
    },
    forceUpdateFindingAudit() {
      this.loadAzureSettings();
    },
    validateTags: function () {
      this.tagsValue = this.tagsValue.map((tag) => tag.replace(/"/g, ''));
      this.tagsValue = this.tagsValue.map((tag) => tag.replace(/'/g, ''));
    },
  },
  beforeMount() {
    this.finding && this.getAnalysis();
  },
  mounted() {
    this.getVulnerabilityObject();
    this.loadAzureSettings();
    this.loadAssessmentLink();

    EventBus.$on('updateFindingAudit', this.forceUpdateFindingAudit);
  },
  components: {
    URLSizeExceededModal,
    VulnerabilityDetailsModal,
    BInputGroupFormInput,
    ProjectServices,
    ProjectDashboard,
    ProjectsAzureProjectSettings,
    ProjectEpss,
    ProjectFindings,
    ProjectComponents,
    ProjectPolicyViolations,
    ProjectDependencyGraph,
    BootstrapToggle,
    CalculateNewSeverityModal,
    VueEasyPieChart,
    WorkItemIdModal,
  },
};
</script>
