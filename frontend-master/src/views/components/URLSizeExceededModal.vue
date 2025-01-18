<template>
  <b-modal id="urlSizeExceededModal" size="md" hide-header-close no-stacking>
    <div style="font-size: 15px; color: red">{{ $t('message.warning_3kb_exceeded') }}</div>

    <template v-slot:modal-footer="{ cancel }">
      <b-button size="md" variant="primary" @click="cancel()">{{
          $t('message.close')
        }}</b-button>

    </template>
  </b-modal>
</template>

<script>
import BInputGroupFormInput from '../../forms/BInputGroupFormInput';
import globalVarsMixin from '@/mixins/globalVarsMixin';
import EventBus from '@/shared/eventbus';

export default {
  name: 'URLSizeExceededModal',
  mixins: [globalVarsMixin],
  components: {
    BInputGroupFormInput,
  },
  data: () => {
    return {};
  },
  methods: {
  },
};
</script>
