<template>
  <b-modal id="cancelVerificationModal" size="md" hide-header-close no-stacking>
    <div style="font-size: 15px">{{ $t('message.are_you_sure') }}</div>

    <template v-slot:modal-footer="{ cancel }">
      <b-button size="md" variant="primary" @click="cancelThisModal">{{
        $t('message.no')
      }}</b-button>
      <b-button size="md" variant="secondary" @click="cancelWorkItem">{{
        $t('message.yes')
      }}</b-button>
    </template>
  </b-modal>
</template>

<script>
import BInputGroupFormInput from '../../forms/BInputGroupFormInput';
import globalVarsMixin from '@/mixins/globalVarsMixin';
import EventBus from '@/shared/eventbus';

export default {
  name: 'CancelVerificationModal',
  mixins: [globalVarsMixin],
  components: {
    BInputGroupFormInput,
  },
  data: () => {
    return {};
  },
  methods: {
    cancelThisModal: function () {
      this.$root.$emit('bv::hide::modal', 'cancelVerificationModal');
      this.$root.$emit('bv::show::modal', 'workItemIdModal');
    },
    cancelWorkItem: function () {
      this.$root.$emit('bv::hide::modal', 'cancelVerificationModal');
      this.$root.$emit('bv::hide::modal', 'cancelVerificationModal');
      EventBus.$emit('resetValues');
    },
  },
};
</script>
