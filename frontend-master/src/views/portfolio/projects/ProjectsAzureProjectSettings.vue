<template>
  <div>
    <div style="width: 50%">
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
      <div style="text-align: right">
        <b-button
          size="md"
          variant="primary"
          @click="setAzureProjectSettings"
          >{{ $t('message.update') }}</b-button
        >
      </div>
    </div>
  </div>
</template>

<script>
import $ from 'jquery';
import Vue from 'vue';
import common from '../../../shared/common';
import SeverityProgressBar from '../../components/SeverityProgressBar';
import xssFilters from 'xss-filters';
import permissionsMixin from '../../../mixins/permissionsMixin';
import { loadUserPreferencesForBootstrapTable } from '@/shared/utils';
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
    };
  },
  mounted() {
      this.loadAzureProjectSettings();
  },
  methods: {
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
      `${console.log('URL:', url)}`;
      `${console.log('UUID:', this.uuid)}`;
      `${console.log('Alias:', this.alias)}`;
      `${console.log('Organization:', this.organization)}`;
      this.axios
        .post(url, {
          UUID: this.uuid,
        })
        .then((response) => {
          const data = response.data;
          this.alias = data.project || null;
          this.organization = data.organization || null;
          this.$toastr.s(this.$t('admin.azure_project_settings_loaded'));
          `${console.log('Organization:', this.organization)}`;
          `${console.log('Alias:', this.alias)}`;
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
