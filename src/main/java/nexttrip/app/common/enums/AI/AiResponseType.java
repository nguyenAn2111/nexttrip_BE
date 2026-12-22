package nexttrip.app.common.enums.AI;

import lombok.Getter;

@Getter
public enum AiResponseType {

    //Tra loi thong thuong
    ANSWER,

    //AI hoi lai de bo sung thong tin
    CLARIFICATION,

    //AI de xuat hoat dong nghiep vu
    ACTION_PROPOSAL
}
