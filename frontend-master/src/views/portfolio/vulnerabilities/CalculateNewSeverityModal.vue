<template>
  <b-modal
    id="calculateNewSeverityModal"
    size="xl"
    @show="onShow()"
    hide-header-close
    :title="$t('message.vulnerability_details')"
  >
    <b-tabs class="body-bg-color" style="border: 0; padding: 0">
      <b-tab class="body-bg-color" style="border: 0; padding: 0">
        <template v-slot:title
          ><i class="fa fa-calculator"></i>
          {{ $t('message.cvss_v3') }}</template
        >
        <b-card>
          <b-row>
            <b-col sm="4" class="text-center">
              <vue-easy-pie-chart
                :bar-color="severityColor(cvssV3Score.baseScore)"
                :track-color="recessedColor"
                :scale-color="primaryColor"
                line-cap="butt"
                :line-width="5"
                :scale-length="5"
                :percent="cvssV3Score.baseScore * 10"
                :size="90"
                :animate="true"
                >{{ cvssV3Score.baseScore.toFixed(1) }}</vue-easy-pie-chart
              >
              <h6>{{ $t('message.cvss_base_score_short') }}</h6>
            </b-col>
            <b-col sm="4" class="text-center">
              <vue-easy-pie-chart
                :bar-color="primaryColor"
                :track-color="recessedColor"
                :scale-color="primaryColor"
                line-cap="butt"
                :line-width="5"
                :scale-length="5"
                :percent="cvssV3Score.impactSubScore * 10"
                :size="90"
                :animate="true"
                >{{ cvssV3Score.impactSubScore.toFixed(1) }}</vue-easy-pie-chart
              >
              <h6>{{ $t('message.cvss_impact') }}</h6>
            </b-col>
            <b-col sm="4" class="text-center">
              <vue-easy-pie-chart
                :bar-color="primaryColor"
                :track-color="recessedColor"
                :scale-color="primaryColor"
                line-cap="butt"
                :line-width="5"
                :scale-length="5"
                :percent="cvssV3Score.exploitabilitySubScore * 10"
                :size="90"
                :animate="true"
                >{{
                  cvssV3Score.exploitabilitySubScore.toFixed(1)
                }}</vue-easy-pie-chart
              >
              <h6>{{ $t('message.cvss_exploitability') }}</h6>
            </b-col>
          </b-row>
          <b-row style="margin-top: 2rem">
            <b-col sm="6">
              <b-form-group
                :label="$t('message.cvss_attack_vector')"
                v-slot="{ cvssv3AttackVector }"
              >
                <b-form-radio-group
                  v-model="cvssv3Vector.av"
                  :options="cvssv3Options.av"
                  :aria-describedby="cvssv3AttackVector"
                  name="radios-btn-default"
                  v-on:change="generateCvssV3Vector"
                  button-variant="outline-primary"
                  class="cvss-calc cvss-calc-4-btn"
                  buttons
                />
              </b-form-group>
              <b-form-group
                :label="$t('message.cvss_attack_complexity')"
                v-slot="{ cvssv3AttackComplexity }"
              >
                <b-form-radio-group
                  v-model="cvssv3Vector.ac"
                  :options="cvssv3Options.ac"
                  :aria-describedby="cvssv3AttackComplexity"
                  name="radios-btn-default"
                  v-on:change="generateCvssV3Vector"
                  button-variant="outline-primary"
                  class="cvss-calc cvss-calc-2-btn"
                  buttons
                />
              </b-form-group>
              <b-form-group
                :label="$t('message.cvss_privileges_required')"
                v-slot="{ cvssv3PrivilegesRequired }"
              >
                <b-form-radio-group
                  v-model="cvssv3Vector.pr"
                  :options="cvssv3Options.pr"
                  :aria-describedby="cvssv3PrivilegesRequired"
                  name="radios-btn-default"
                  v-on:change="generateCvssV3Vector"
                  button-variant="outline-primary"
                  class="cvss-calc cvss-calc-3-btn"
                  buttons
                />
              </b-form-group>
              <b-form-group
                :label="$t('message.cvss_user_interaction')"
                v-slot="{ cvssv3UserInteraction }"
              >
                <b-form-radio-group
                  v-model="cvssv3Vector.ui"
                  :options="cvssv3Options.ui"
                  :aria-describedby="cvssv3UserInteraction"
                  name="radios-btn-default"
                  v-on:change="generateCvssV3Vector"
                  button-variant="outline-primary"
                  class="cvss-calc cvss-calc-2-btn"
                  buttons
                />
              </b-form-group>
            </b-col>
            <b-col sm="6">
              <b-form-group
                :label="$t('message.cvss_scope')"
                v-slot="{ cvssv3Scope }"
              >
                <b-form-radio-group
                  v-model="cvssv3Vector.s"
                  :options="cvssv3Options.s"
                  :aria-describedby="cvssv3Scope"
                  name="radios-btn-default"
                  v-on:change="generateCvssV3Vector"
                  button-variant="outline-primary"
                  class="cvss-calc cvss-calc-2-btn"
                  buttons
                />
              </b-form-group>
              <b-form-group
                :label="$t('message.cvss_confidentiality_impact')"
                v-slot="{ cvssv3ConfidentialityImpact }"
              >
                <b-form-radio-group
                  v-model="cvssv3Vector.c"
                  :options="cvssv3Options.c"
                  :aria-describedby="cvssv3ConfidentialityImpact"
                  name="radios-btn-default"
                  v-on:change="generateCvssV3Vector"
                  button-variant="outline-primary"
                  class="cvss-calc cvss-calc-3-btn"
                  buttons
                />
              </b-form-group>
              <b-form-group
                :label="$t('message.cvss_integrity_impact')"
                v-slot="{ cvssv3IntegrityImpact }"
              >
                <b-form-radio-group
                  v-model="cvssv3Vector.i"
                  :options="cvssv3Options.i"
                  :aria-describedby="cvssv3IntegrityImpact"
                  name="radios-btn-default"
                  v-on:change="generateCvssV3Vector"
                  button-variant="outline-primary"
                  class="cvss-calc cvss-calc-3-btn"
                  buttons
                />
              </b-form-group>
              <b-form-group
                :label="$t('message.cvss_availability_impact')"
                v-slot="{ cvssv3AvailabilityImpact }"
              >
                <b-form-radio-group
                  v-model="cvssv3Vector.a"
                  :options="cvssv3Options.a"
                  :aria-describedby="cvssv3AvailabilityImpact"
                  name="radios-btn-default"
                  v-on:change="generateCvssV3Vector"
                  button-variant="outline-primary"
                  class="cvss-calc cvss-calc-3-btn"
                  buttons
                />
              </b-form-group>
            </b-col>
          </b-row>
        </b-card>
      </b-tab>
    </b-tabs>
    <template v-slot:modal-footer="{ cancel }">
      <b-button size="md" variant="secondary" @click="cancel()">{{
        $t('message.close')
      }}</b-button>
      <b-button
        size="md"
        variant="primary"
        @click="updateVulnerability()"
        v-show="true"
        v-permission="PERMISSIONS.VULNERABILITY_MANAGEMENT"
        >{{ $t('message.update') }}</b-button
      >
    </template>
  </b-modal>
</template>

<script>
import permissionsMixin from '../../../mixins/permissionsMixin';
import VueEasyPieChart from 'vue-easy-pie-chart';
import { getStyle } from '@coreui/coreui/dist/js/coreui-utilities';
import common from '../../../shared/common';

export default {
  name: 'VulnerabilityDetailsVulnerabilityModal',
  mixins: [permissionsMixin],
  components: {
    VueEasyPieChart,
  },
  props: {
    vulnProp: Object,
  },
  data() {
    return {
      primaryColor: getStyle('--primary'),
      recessedColor: getStyle('--recessed'),
      criticalColor: getStyle('--severity-critical'),
      highColor: getStyle('--severity-high'),
      mediumColor: getStyle('--severity-medium'),
      lowColor: getStyle('--severity-low'),
      selectableAliases: [],
      affectedVersionAttributions: [],
      isFirstMount: true,
      vulnerability: {
        vulnId: null,
        source: 'INTERNAL',
        affectedComponents: [],
      },
      severities: [
        {
          value: null,
          text: this.$i18n.t('severity.derive_from_cvss_or_owasp_rr'),
        },
        { value: 'CRITICAL', text: this.$i18n.t('severity.critical') },
        { value: 'HIGH', text: this.$i18n.t('severity.high') },
        { value: 'MEDIUM', text: this.$i18n.t('severity.medium') },
        { value: 'LOW', text: this.$i18n.t('severity.low') },
        { value: 'INFO', text: this.$i18n.t('severity.info') },
        { value: 'UNASSIGNED', text: this.$i18n.t('severity.unassigned') },
      ],
      cvssv3Vector: {
        av: null,
        ac: null,
        pr: null,
        ui: null,
        s: null,
        c: null,
        i: null,
        a: null,
      },
      cvssV3Score: {
        baseScore: 0,
        impactSubScore: 0,
        exploitabilitySubScore: 0,
      },
      cvssv3Options: {
        av: [
          { text: this.$i18n.t('message.cvss_physical'), value: 'P' },
          { text: this.$i18n.t('message.cvss_local'), value: 'L' },
          { text: this.$i18n.t('message.cvss_adjacent'), value: 'A' },
          { text: this.$i18n.t('message.cvss_network'), value: 'N' },
        ],
        ac: [
          { text: this.$i18n.t('message.cvss_low'), value: 'L' },
          { text: this.$i18n.t('message.cvss_high'), value: 'H' },
        ],
        pr: [
          { text: this.$i18n.t('message.cvss_none'), value: 'N' },
          { text: this.$i18n.t('message.cvss_low'), value: 'L' },
          { text: this.$i18n.t('message.cvss_high'), value: 'H' },
        ],
        ui: [
          { text: this.$i18n.t('message.cvss_none'), value: 'N' },
          { text: this.$i18n.t('message.cvss_required'), value: 'R' },
        ],
        s: [
          { text: this.$i18n.t('message.cvss_unchanged'), value: 'U' },
          { text: this.$i18n.t('message.cvss_changed'), value: 'C' },
        ],
        c: [
          { text: this.$i18n.t('message.cvss_none'), value: 'N' },
          { text: this.$i18n.t('message.cvss_low'), value: 'L' },
          { text: this.$i18n.t('message.cvss_high'), value: 'H' },
        ],
        i: [
          { text: this.$i18n.t('message.cvss_none'), value: 'N' },
          { text: this.$i18n.t('message.cvss_low'), value: 'L' },
          { text: this.$i18n.t('message.cvss_high'), value: 'H' },
        ],
        a: [
          { text: this.$i18n.t('message.cvss_none'), value: 'N' },
          { text: this.$i18n.t('message.cvss_low'), value: 'L' },
          { text: this.$i18n.t('message.cvss_high'), value: 'H' },
        ],
      },
      columns: [
        {
          title: this.$t('message.component'),
          field: 'versionRange',
          sortable: true,
        },
        {
          title: this.$t('message.reported_by'),
          field: 'reportedBy',
          sortable: true,
          formatter(source) {
            return common.formatSourceLabel(source);
          },
        },
        {
          title: this.$t('message.first_seen'),
          field: 'firstSeenAt',
          sortable: true,
          visible: false, // Hide per default to not overload the table
          formatter(timestamp) {
            return typeof timestamp === 'number'
              ? common.formatTimestamp(timestamp, true)
              : '-';
          },
        },
        {
          title: this.$t('message.last_seen'),
          field: 'lastSeenAt',
          sortable: true,
          formatter(timestamp) {
            return typeof timestamp === 'number'
              ? common.formatTimestamp(timestamp, true)
              : '-';
          },
        },
      ],
      options: {
        search: true,
        showColumns: true,
        showRefresh: false,
        pagination: true,
        silentSort: false,
        sidePagination: 'client',
        pageList: '[10, 25]',
        pageSize: 10,
        toolbar: '#vulnerableSoftwareToolbar',
      },
    };
  },
  watch: {
    vulnProp(newVuln, oldVuln) {
      if (
        !this.vulnerability.uuid ||
        (oldVuln.uuid && newVuln.uuid && oldVuln.uuid !== newVuln.uuid)
      ) {
        this.cvssv3Vector = {
          av: null,
          ac: null,
          pr: null,
          ui: null,
          s: null,
          c: null,
          i: null,
          a: null,
        };
        this.cvssV3Score = {
          baseScore: 0,
          impactSubScore: 0,
          exploitabilitySubScore: 0,
        };
        this.vulnerability = newVuln;
        this.onShow();
      }
    },
  },

  methods: {
    onShow: function () {
      this.parseCvssV3Vector();
      if (
        this.vulnerability &&
        this.vulnerability.cvssV3Vector &&
        this.vulnerability.cvssV3Vector.length > 0
      ) {
        this.retrieveCvssScore(this.vulnerability.cvssV3Vector, 3);
      }
    },
    updateVulnerability: function () {
      this.$emit('cvss-v3', {
        cvssV3Vector: this.generateCvssV3Vector(),
        baseScore: this.cvssV3Score.baseScore,
        severity: this.computedCvssSeverity(),
        impactSubScore: this.cvssV3Score.impactSubScore,
        exploitabilitySubScore: this.cvssV3Score.exploitabilitySubScore,
      });
      this.$root.$emit('bv::hide::modal', 'calculateNewSeverityModal');
    },
    computedCvssSeverity: function () {
      let severity = 'UNASSIGNED';
      if (this.cvssV3Score && this.cvssV3Score.baseScore) {
        if (this.cvssV3Score.baseScore >= 9) {
          severity = 'CRITICAL';
        } else if (this.cvssV3Score.baseScore >= 7) {
          severity = 'HIGH';
        } else if (this.cvssV3Score.baseScore >= 4) {
          severity = 'MEDIUM';
        } else if (this.cvssV3Score.baseScore > 0) {
          severity = 'LOW';
        }
      }
      return severity;
    },
    parseCvssV3Vector: function () {
      const vector = {};
      console.log("parse " + this.vulnerability.cvssV3Vector);
      if (this.vulnerability && this.vulnerability.cvssV3Vector) {
        this.vulnerability.cvssV3Vector.split('/').forEach((v) => {
          const temp = v.split(':');
          vector[temp[0].replace(/[^a-z]/gi, '')] = temp[1].replace(
            /[^a-z]/gi,
            '',
          );
        });
        this.cvssv3Vector.ac = vector.AC;
        this.cvssv3Vector.av = vector.AV;
        this.cvssv3Vector.pr = vector.PR;
        this.cvssv3Vector.ui = vector.UI;
        this.cvssv3Vector.s = vector.S;
        this.cvssv3Vector.c = vector.C;
        this.cvssv3Vector.i = vector.I;
        this.cvssv3Vector.a = vector.A;
        if (
          this.vulnerability.cvssV3BaseScore &&
          this.vulnerability.cvssV3ImpactSubScore &&
          this.vulnerability.cvssV3ExploitabilitySubScore
        ) {
          this.cvssV3Score.baseScore = this.vulnerability.cvssV3BaseScore;
          this.cvssV3Score.impactSubScore =
            this.vulnerability.cvssV3ImpactSubScore;
          this.cvssV3Score.exploitabilitySubScore =
            this.vulnerability.cvssV3ExploitabilitySubScore;
        } else {
          this.retrieveCvssScore(this.vulnerability.cvssV3Vector, 3);
        }
      }
      return vector;
    },
    generateCvssV3Vector: function () {
      if (
        this.cvssv3Vector.av != null &&
        this.cvssv3Vector.ac != null &&
        this.cvssv3Vector.pr != null &&
        this.cvssv3Vector.ui != null &&
        this.cvssv3Vector.s != null &&
        this.cvssv3Vector.c != null &&
        this.cvssv3Vector.i != null &&
        this.cvssv3Vector.a != null
      ) {
        let vector =
          '(AV:' +
          this.cvssv3Vector.av +
          '/AC:' +
          this.cvssv3Vector.ac +
          '/PR:' +
          this.cvssv3Vector.pr +
          '/UI:' +
          this.cvssv3Vector.ui +
          '/S:' +
          this.cvssv3Vector.s +
          '/C:' +
          this.cvssv3Vector.c +
          '/I:' +
          this.cvssv3Vector.i +
          '/A:' +
          this.cvssv3Vector.a +
          ')';


        this.retrieveCvssScore(vector, 3);
        return vector;
      }
      return null;
    },
    retrieveCvssScore: function (vector, cvssVersion) {
      console.log("retrieve " + this.vulnerability.cvssV3Vector);

      let url = `${this.$api.BASE_URL}/${this.$api.URL_CALCULATOR_CVSS}`;
      this.axios
        .get(url, { params: { vector: vector } })
        .then((response) => {
          if (cvssVersion === 2) {
            this.cvssV2Score.baseScore = response.data.baseScore;
            this.cvssV2Score.impactSubScore = response.data.impactSubScore;
            this.cvssV2Score.exploitabilitySubScore =
              response.data.exploitabilitySubScore;
          } else if (cvssVersion === 3) {
            this.cvssV3Score.baseScore = response.data.baseScore;
            this.cvssV3Score.impactSubScore = response.data.impactSubScore;
            this.cvssV3Score.exploitabilitySubScore =
              response.data.exploitabilitySubScore;
          }
        })
        .catch((error) => {
          this.$toastr.w(this.$t('condition.unsuccessful_action'));
          console.log(error);
        });
    },

    passCvssScore: function (vector) {
      this.$emit('cvss-v3', {
        cvssV3Vector: vector,
        baseScore: this.cvssV3Score.baseScore,
        severity: this.computedCvssSeverity(),
        impactSubScore: this.cvssV3Score.impactSubScore,
        exploitabilitySubScore: this.cvssV3Score.exploitabilitySubScore,
      });
    },
    severityColor(score) {
      if (!score) {
        return this.primaryColor;
      } else if (score >= 9.0) {
        return this.criticalColor;
      } else if (score >= 7.0) {
        return this.highColor;
      } else if (score >= 4.0) {
        return this.mediumColor;
      } else {
        return this.lowColor;
      }
    },
    resetValues: function () {
      this.cvssV3Score = {
        baseScore: 0,
        impactSubScore: 0,
        exploitabilitySubScore: 0,
      };
      this.cvssv3Vector = {
        av: null,
        ac: null,
        pr: null,
        ui: null,
        s: null,
        c: null,
        i: null,
        a: null,
      };
      this.vulnerability = {
        vulnId: null, // This has to be null on initial load so that the vulnId gets populated.
      };
    },
  },

  mounted() {
    if (
      this.vulnerability &&
      this.vulnerability.cvssV3Vector &&
      this.vulnerability.cvssV3Vector.length > 0
    ) {
      this.parseCvssV3Vector();
    }
  },
};
</script>

<style lang="scss">
@import '../../../assets/scss/vendors/vue-tags-input/vue-tags-input';
</style>

<style>
.cvss-calc {
  width: 100%;
}

.cvss-calc-2-btn > .btn {
  width: 50%;
  max-width: 50%;
}

.cvss-calc-3-btn > .btn {
  width: 33%;
  max-width: 33%;
}

.cvss-calc-4-btn > .btn {
  width: 25%;
  max-width: 25%;
}

.vue-easy-pie-chart .inner-text {
  color: var(--primary-lighter);
  font-size: 2rem;
  font-weight: bold;
}
</style>
