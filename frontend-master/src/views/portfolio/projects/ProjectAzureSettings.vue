<template>
  <div>
    <b-row class="expanded-row">
      <b-col sm="7">
        <b-input-group-form-input
          style="width: 50%"
          id="work-item-name-input"
          input-group-size="mb-3"
          type="text"
          v-model="workItemName"
          lazy="true"
          autofocus="false"
          :label="$t('message.work_item_name')"
          :state="null"
        />
        <b-input-group-form-input
          style="width: 50%"
          id="prefix-input"
          input-group-size="mb-3"
          type="text"
          v-model="prefix"
          lazy="true"
          autofocus="false"
          :label="$t('message.prefix')"
          :state="null"
        />
        <div style="margin-bottom: 1rem; width: 50%">
          <label for="tags-azure"> Tags </label>
          <b-form-tags
            input-id="tags-azure"
            v-model="tagsValue"
            @input="validateTags"
          >
          </b-form-tags>
        </div>

        <hr class="hr-line" style="margin-top: 1rem; width: 50%; float: left" />

        <div style="clear: both; align-items: center; display: flex; gap: 1rem">
          <b-input-group-form-input
            style="width: 50%"
            id="base-url-input"
            input-group-size="mb-3"
            type="text"
            v-model="baseURL"
            lazy="true"
            required="true"
            feedback="true"
            autofocus="false"
            :label="$t('message.azure_base_url')"
            :feedback-text="$t('admin.required_azure_base_url')"
          />
          <span
            style="
              align-self: center;
              font-size: 2rem;
              color: #1c3651;
              padding-bottom: 0.7rem;
            "
            >/</span
          >

          <b-input-group-form-input
            style="width: 30%"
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

          <span
            style="
              align-self: center;
              font-size: 2rem;
              color: #1c3651;
              padding-bottom: 0.7rem;
            "
            >/</span
          >

          <b-input-group-form-input
            style="width: 30%"
            id="azure-alias-input"
            input-group-size="mb-3"
            type="text"
            v-model="azureAlias"
            lazy="true"
            required="true"
            feedback="true"
            autofocus="false"
            :label="$t('message.azure_project_alias')"
            :feedback-text="$t('admin.required_azure_alias')"
          />
        </div>

        <b-form-group
          :label="$t('message.azure_assessment_creation_method')"
          v-slot="{ ariaDescribedby }"
        >
          <b-form-radio-group
            v-model="selectedAssessmentCreation"
            :aria-describedby="ariaDescribedby"
            name="some-radios"
          >
            <b-form-radio value="URL"
              >{{ $t('message.create_assessment_url') }}
            </b-form-radio>
            <b-form-radio value="API"
              >{{ $t('message.create_assessment_api') }}
            </b-form-radio>
          </b-form-radio-group>
        </b-form-group>

        <div
          v-if="selectedAssessmentCreation === 'API'"
          style="font-size: 1rem; font-weight: bold"
        >
          <div v-if="patExists" style="color: lightgreen">
            <i class="fa fa-check-circle" />
            {{ $t('message.pat_does_not_exist_in_database') }}
          </div>
          <div v-else style="color: red">
            <i class="fa fa-exclamation-circle" />
            {{ $t('message.pat_exists_in_database') }}
          </div>
        </div>

        <b-form-group :disabled="selectedAssessmentCreation !== 'API'">
          <b-input-group-form-input
            style="width: 80%"
            id="api-key-input"
            input-group-size="mb-3"
            type="password"
            v-model="pat"
            lazy="true"
            feedback="true"
            autofocus="false"
            :label="$t('message.pat')"
            :feedback-text="$t('admin.required_pat')"
          />
        </b-form-group>
      </b-col>
    </b-row>
    <div style="text-align: right">
      <b-button size="md" variant="primary" @click="updateSettings">{{
        $t('message.update')
      }}</b-button>
    </div>
  </div>
</template>

<script>
import $ from 'jquery';
import permissionsMixin from '../../../mixins/permissionsMixin';
import BInputGroupFormInput from '@/forms/BInputGroupFormInput.vue';
import globalVarsMixin from '@/mixins/globalVarsMixin';
import EventBus from '@/shared/eventbus';
import { getToken } from '@/shared/permissions';

export default {
  components: { BInputGroupFormInput },
  mixins: [permissionsMixin, globalVarsMixin],
  props: {
    uuid: String,
  },
  data() {
    return {
      organization: null,
      azureAlias: null,
      patExists: false,
      data: [],
      tagsValue: [],
      pat: '',
      prefix: '',
      baseURL: '',
      workItemName: 'BUG_DT',
      selectedAssessmentCreation: 'URL',
    };
  },
  mounted() {
    this.loadAzureProjectSettings();
  },
  methods: {
    initializeTooltips: function () {
      $('[data-toggle="tooltip"]').tooltip();
    },
    updateSettings: async function () {
      await this.setAliasOrganizationSettings();
      if (this.selectedAssessmentCreation === 'API') {
        await this.doesPatExistInDatabase();
        if (!this.patExists && this.pat === '') {
          this.$toastr.w(this.$t('message.pat_not_defined_for_organization'));
        } else if (this.patExists && this.pat === '') {
          this.$toastr.s(this.$t('message.pat_loaded_from_database'));
        } else {
          await this.setPatOrganizationSettings();
        }
        await this.doesPatExistInDatabase();
      }
    },
    setAliasOrganizationSettings: async function () {
      let url = `${this.$api.BASE_URL}/${this.$api.URL_SAVE_AZURE_PROJECT}`;
      try {
        await this.axios.post(url, {
          UUID: this.uuid,
          azureAlias: this.azureAlias,
          organization: this.organization,
          workItemName: this.workItemName,
          tags: this.tagsValue.join(','),
          prefix: this.prefix,
          useApi: this.selectedAssessmentCreation === 'API',
          baseURL: this.baseURL,
        });
        this.$toastr.s(this.$t('message.azure_settings_updated'));
        EventBus.$emit('updateFindingAudit');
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
    setPatOrganizationSettings: async function () {
      let url = `${this.$api.BASE_URL}/${this.$api.URL_SAVE_PAT}`;
      const jwt = getToken();

      try {
        await this.axios.post(
          url,
          {
            username: this.currentUser.username,
            organization: this.organization,
            pat: this.pat,
          },
          {
            headers: {
              Authorization: `Bearer ${jwt}`,
            },
          },
        );
        this.$toastr.s('PAT updated!');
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
    doesPatExistInDatabase: async function () {
      const url = `${this.$api.BASE_URL}/${this.$api.URL_PAT_EXISTS}`;
      const jwt = getToken();
      try {
        const response = await this.axios.post(
          url,
          {
            username: this.currentUser.username,
            organization: this.organization,
          },
          {
            headers: {
              Authorization: `Bearer ${jwt}`,
            },
          },
        );
        this.patExists = response.data;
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
    loadAzureProjectSettings: function () {
      let url = `${this.$api.BASE_URL}/${this.$api.URL_GET_AZURE_PROJECT_INFO}/${this.uuid}`;
      this.axios
        .post(url, {
          UUID: this.uuid,
        })
        .then((response) => {
          const data = response.data;
          this.azureAlias = data.azureAlias || null;
          this.organization = data.organization || null;
          this.workItemName = data.workItemName;
          this.prefix = data.prefix || null;
          this.tagsValue = data.tags.split(',') || [];
          this.baseURL = data.baseURL || 'dev.azure.com';
          this.doesPatExistInDatabase();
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

      url = `${this.$api.BASE_URL}/${this.$api.URL_GET_AZURE_ASSESSMENT_METHOD_TYPE}/${this.uuid}`;

      this.axios
        .post(url, {
          UUID: this.uuid,
        })
        .then((response) => {
          const data = response.data;
          this.selectedAssessmentCreation = data || 'URL';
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
    validateTags: function () {
      this.tagsValue = this.tagsValue.map((tag) => tag.replace(/["']/g, ''));
    },
  },
};
</script>
