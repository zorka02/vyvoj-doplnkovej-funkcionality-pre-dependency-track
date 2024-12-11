<template>
  <b-modal
    id="azureSettingsModal"
    size="md"
    @hidden="resetValues"
    hide-header-close
    no-stacking
    :title="$t('message.profile_azure_settings')"
  >
    <!--    <b-form-group label="Assessment creation" v-slot="{ ariaDescribedby }">-->
    <!--      <b-form-radio v-model="selected" :aria-describedby="ariaDescribedby" name="some-radios" value="A">Through AzureDevops Personal Access Token</b-form-radio>-->
    <!--      <b-form-radio v-model="selected" :aria-describedby="ariaDescribedby" name="some-radios" value="B">Through link</b-form-radio>-->
    <!--    </b-form-group>-->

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

    <b-input-group-form-input
      id="api-key-input"
      input-group-size="mb-3"
      type="password"
      v-model="pat"
      lazy="true"
      required="true"
      feedback="true"
      autofocus="false"
      :label="$t('message.pat')"
      :feedback-text="$t('admin.required_pat')"
    />

    <template v-slot:modal-footer="{ cancel }">
      <b-button size="md" variant="secondary" @click="cancel()">{{
        $t('message.close')
      }}</b-button>
      <b-button size="md" variant="primary" @click="updateAzureSettings()">{{
        $t('message.update')
      }}</b-button>
    </template>
  </b-modal>
</template>

<script>
import BInputGroupFormInput from '../../forms/BInputGroupFormInput';
import globalVarsMixin from '@/mixins/globalVarsMixin';
import { getToken } from '@/shared/permissions';

export default {
  name: 'AzureSettingsModal',
  mixins: [globalVarsMixin],
  components: {
    BInputGroupFormInput,
  },
  data: () => {
    return {
      organization: null,
      pat: null,
    };
  },
  methods: {
    updateAzureSettings: function () {
      let url = `${this.$api.BASE_URL}/${this.$api.URL_SAVE_PAT}`;
      const jwt = getToken();
      this.axios
        .post(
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
        )
        .then(() => {
          this.$toastr.s(this.$t('message.pat_updated'));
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
      this.$root.$emit('bv::hide::modal', 'azureSettingsModal');
    },
    resetValues: function () {
      this.organization = null;
      this.pat = null;
    },
  },
};
</script>
