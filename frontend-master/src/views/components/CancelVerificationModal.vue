<template>
  <b-modal
    id="cancelVerificationModal"
    size="md"
    hide-header-close
    no-stacking
    :title="$t('message.are_you_sure')"
  >
    <div>ee</div>

    <template v-slot:modal-footer="{ cancel }">
      <b-button size="md" variant="primary" @click="cancel()">{{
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

export default {
  name: 'CancelVerificationModal',
  mixins: [globalVarsMixin],
  components: {
    BInputGroupFormInput,
  },
  data: () => {
    return {

    };
  },
  methods: {
    cancelWorkItem: function () {

    },
  },
};
</script>

