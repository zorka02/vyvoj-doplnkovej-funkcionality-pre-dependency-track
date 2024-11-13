<template>
  <b-modal
    id="azureSettingsModal"
    size="md"
    @show="getSelf"
    @hidden="resetValues"
    hide-header-close
    no-stacking
    :title="$t('message.profile_azure_settings')"
  >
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
      type="text"
      v-model="api_key"
      lazy="true"
      required="true"
      feedback="true"
      autofocus="false"
      :label="$t('message.api_key')"
      :feedback-text="$t('admin.required_api_key')"
    />



    <template v-slot:modal-footer="{ cancel }">
      <b-button size="md" variant="secondary" @click="cancel()">{{
        $t('message.close')
      }}</b-button>
      <b-button size="md" variant="primary" @click="updateUser()">{{
        $t('message.update')
      }}</b-button>
    </template>
  </b-modal>
</template>

<script>
import BInputGroupFormInput from '../../forms/BInputGroupFormInput';
import globalVarsMixin from '@/mixins/globalVarsMixin';
import EventBus from '@/shared/eventbus';

export default {
  name: 'AzureSettingsModal',
  mixins: [globalVarsMixin],
  components: {
    BInputGroupFormInput,
  },
  data: () => {
    return {
      organization: null,
    };
  },
  methods: {
    getSelf: function () {
    },
    updateUser: function () {
      let url = `${this.$api.BASE_URL}/${this.$api.URL_USER_MANAGED}`;
      this.axios
        .post(url, {
          username: this.username,
          fullname: this.fullname,
          email: this.email,
        })
        .then((response) => {
          EventBus.$emit('profileUpdated');
          this.$emit('refreshTable');
          this.$toastr.s(this.$t('message.profile_updated'));
        })
        .catch((error) => {
          this.$toastr.w(this.$t('condition.unsuccessful_action'));
        });
      this.$root.$emit('bv::hide::modal', 'azureSettingsModal');
    },
    resetValues: function () {
      this.username = null;
      this.fullname = null;
      this.email = null;
    },
  },
};
</script>
