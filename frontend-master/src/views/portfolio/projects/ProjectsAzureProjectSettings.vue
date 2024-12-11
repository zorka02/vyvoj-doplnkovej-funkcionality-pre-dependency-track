<template>
  <div>
    <b-row class="expanded-row">
      <b-col sm="6">
        <b-input-group-form-input
          id="azure-alias-input"
          input-group-size="mb-3"
          type="text"
          v-model="alias"
          lazy="true"
          required="true"
          feedback="true"
          autofocus="false"
          :label="$t('message.azure_project_alias')"
          :feedback-text="$t('admin.required_azure_alias')"
        />
        <b-input-group-form-input
          id="organization-input"
          input-group-size="mb-3"
          type="text"
          v-model="organization"
          lazy="true"
          required="true"
          feedback="true"
          autofocus="false"
          :label="$t('message.organization')"
          :feedback-text="$t('admin.required_organization')"
        />

        <!--        <b-form-group label="Individual radios" v-slot="{ ariaDescribedby }">-->
        <!--          <b-form-radio-group-->
        <!--            v-model="selected"-->
        <!--            :aria-describedby="ariaDescribedby"-->
        <!--            name="some-radios"-->
        <!--          >-->
        <!--            <b-form-radio value="url"-->
        <!--              >{{ $t('message.create_assessment_url') }}-->
        <!--            </b-form-radio>-->
        <!--            <b-form-radio value="api"-->
        <!--              >{{ $t('message.create_assessment_api') }}-->
        <!--            </b-form-radio>-->
        <!--          </b-form-radio-group>-->
        <!--        </b-form-group>-->
        <!--        <div class="mt-3">Selected: <strong>{{ selected }}</strong></div>-->
        <!--        <b-input-group-form-input-->
        <!--          id="api-key-input"-->
        <!--          input-group-size="mb-3"-->
        <!--          type="password"-->
        <!--          v-model="pat"-->
        <!--          lazy="true"-->
        <!--          feedback="true"-->
        <!--          autofocus="false"-->
        <!--          :label="$t('message.pat')"-->
        <!--          :feedback-text="$t('admin.required_pat')"-->
        <!--          v-bind:disabled="selected !== 'api'"-->
        <!--        />-->
      </b-col>
    </b-row>
    <div style="text-align: right">
      <b-button size="md" variant="primary" @click="setAzureProjectSettings">{{
        $t('message.update')
      }}</b-button>
    </div>
  </div>
</template>

<script>
import $ from 'jquery';
import permissionsMixin from '../../../mixins/permissionsMixin';
import BInputGroupFormInput from '@/forms/BInputGroupFormInput.vue';

export default {
  components: { BInputGroupFormInput },
  mixins: [permissionsMixin],
  props: {
    uuid: String,
  },
  data() {
    return {
      data: [],
      organization: null,
      alias: null,
      pat: '',
      selected: '',
    };
  },
  mounted() {
    this.loadAzureProjectSettings();
  },
  methods: {
    isApiMethodSet: function () {
      return this.selected === 'api';
    },
    initializeTooltips: function () {
      $('[data-toggle="tooltip"]').tooltip();
    },
    setAzureProjectSettings: function () {
      let url = `${this.$api.BASE_URL}/${this.$api.URL_SAVE_AZURE_PROJECT}`;
      this.axios
        .post(url, {
          UUID: this.uuid,
          azureAlias: this.alias,
          organization: this.organization,
        })
        .then(() => {
          this.$toastr.s(this.$t('admin.azure_project_settings'));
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
    loadAzureProjectSettings: function () {
      let url = `${this.$api.BASE_URL}/${this.$api.URL_GET_AZURE_PROJECT_INFO}/${this.uuid}`;
      this.axios
        .post(url, {
          UUID: this.uuid,
        })
        .then((response) => {
          const data = response.data;
          this.alias = data.project || null;
          this.organization = data.organization || null;
          // this.$toastr.s(this.$t('admin.azure_project_settings_loaded'));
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
  },
};
</script>
