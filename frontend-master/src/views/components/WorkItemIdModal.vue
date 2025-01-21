<template>
  <div>
    <b-modal
      id="workItemIdModal"
      size="md"
      hide-header-close
      no-stacking
      :title="$t('message.work_item_id')"
    >
      <div>{{ $t('admin.insert_work_item_id_prompt') }}</div>
      <div style="margin-top: 1rem">
        <div>{{ $t('admin.insert_work_item_id_label') }}</div>
        <b-input-group-form-input
          style="width: 30%; margin-top: 0.4rem"
          id="organization-input"
          input-group-size="mb-3"
          type="text"
          v-model="workItemId"
          lazy="true"
          required="true"
          feedback="true"
          autofocus="false"
          :feedback-text="$t('admin.work_item_id_required')"
        />
      </div>

      <template v-slot:modal-footer="{ cancel }">
        <b-button
          size="md"
          variant="secondary"
          v-b-modal.cancelVerificationModal
          >{{ $t('message.close') }}</b-button
        >
        <b-button size="md" variant="primary" @click="saveWorkItemURL">{{
          $t('message.update')
        }}</b-button>
      </template>
    </b-modal>
    <cancel-verification-modal />
  </div>
</template>

<script>
import BInputGroupFormInput from '../../forms/BInputGroupFormInput';
import globalVarsMixin from '@/mixins/globalVarsMixin';
import CancelVerificationModal from '@/views/components/CancelVerificationModal.vue';
import EventBus from '@/shared/eventbus';

export default {
  name: 'WorkItemIdModal',
  mixins: [globalVarsMixin],
  components: {
    CancelVerificationModal,
    BInputGroupFormInput,
  },
  data: () => {
    return {
      workItemId: '',
    };
  },
  methods: {
    saveWorkItemURL: function () {
      if (this.workItemId === '') {
        this.$toastr.w(this.$t('admin.work_item_id_required'));
        return;
      }
      this.$emit('work-item-updated', { workItemId: this.workItemId });
      this.$root.$emit('bv::hide::modal', 'workItemIdModal');

      this.resetValues();
    },
    resetValues: function () {
      this.workItemId = '';
    },
  },
  mounted() {
    EventBus.$on('resetValues', this.resetValues);
  },
};
</script>
