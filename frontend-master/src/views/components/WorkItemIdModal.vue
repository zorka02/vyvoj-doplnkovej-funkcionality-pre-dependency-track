<template>
  <b-modal
    id="workItemIdModal"
    size="md"
    @hidden="resetValues"
    hide-header-close
    no-stacking
    :title="$t('message.work_item_id')"
  >
    <div>
      Please insert the ID of a new work item in Azure.
    </div>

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
  name: 'WorkItemIdModal',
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
    resetValues: function () {
      this.organization = null;
      this.pat = null;
    },
  },
};
</script>
