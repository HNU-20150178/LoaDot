package com.loadot.dto.response;

import com.loadot.dto.*;
import com.loadot.entity.Character;
import com.loadot.util.DataUtil;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
public class CharacterInfoResponse {

    private final Long id;
    private final String characterName;
    private final String serverName;
    private final String characterClassName;
    private final Integer characterLevel;
    private final Integer expeditionLevel;

    private final String itemAvgLevel;
    private final Double itemAvgLevelDouble;

    private final String combatPower;
    private final Double combatPowerDouble;

    private final String title;
    private final String guildName;
    private final String guildMemberGrade;

    private final Integer townLevel;
    private final String townName;

    private final Integer usingSkillPoint;
    private final Integer totalSkillPoint;
    private final Integer honorPoint;

    private final String characterImage;
    private final String symbol;
    private final String decorationEmblems;

    // 기본 스탯
    private final List<StatResponse> combatStats;
    private final BaseStatResponse baseStats;
    private final List<CharacterInfoDto.TendencyDto> tendencies;
    private final CharacterInfoDto.DecorationDto decorations;

    // 아크패시브
    private final String arkPassiveTitle;

    private final boolean isArkPassive;

    private final List<CharacterArkPassiveDto.PointsDto> arkPassivePoints;

    private final List<ArkPassiveEffectResponse> arkPassiveEffects;

    // 아크그리드 슬롯
    private final List<ArkGridSlotResponse> arkGridSlots;
    private final List<CharacterArkGridDto.EffectsDto> arkGridEffects;

    // 각인
    private final List<CharacterEngravingsDto.ArkPassiveEffect> engravingsArkPassiveEffects;

    // 카드
    private final List<CardResponse> cards;
    private final String cardSetName;
    private final List<String> cardSetEffects;

    // 보석
    private final List<GemResponse> gems;

    // 캐릭터 장비
    private final List<CharacterInfoResponse.EquipmentResponse> equipments;
    private final List<CharacterSiblingDto> siblings;
    private final LocalDateTime updatedAt;

    private CharacterInfoResponse(Character character,
                                  CharacterInfoDto characterInfoDto,
                                  CharacterArkPassiveDto characterArkPassiveDto,
                                  CharacterArkGridDto characterArkGridDto,
                                  CharacterEngravingsDto characterEngravingsDto,
                                  CharacterCardsDto characterCardsDto,
                                  List<CharacterEquipmentDto> characterEquipmentDtoList,
                                  CharacterGemsDto characterGemsDto,
                                  List<CharacterSiblingDto> siblings) {
        this.siblings = siblings == null ? List.of() : siblings;
        this.id                 = character.getId();
        this.characterName      = character.getCharacterName();
        this.serverName         = character.getServerName();
        this.characterClassName = character.getCharacterClassName();
        this.characterLevel     = character.getCharacterLevel();
        this.expeditionLevel    = character.getExpeditionLevel();
        this.itemAvgLevel       = character.getItemAvgLevel();
        this.itemAvgLevelDouble = character.getItemAvgLevelDouble();
        this.combatPower        = character.getCombatPower();
        this.combatPowerDouble  = character.getCombatPowerDouble();
        this.title              = character.getTitle();
        this.guildName          = character.getGuildName();
        this.guildMemberGrade   = character.getGuildMemberGrade();
        this.townLevel          = character.getTownLevel();
        this.townName           = character.getTownName();
        this.usingSkillPoint    = character.getUsingSkillPoint();
        this.totalSkillPoint    = character.getTotalSkillPoint();
        this.honorPoint         = character.getHonorPoint();
        this.characterImage     = character.getCharacterImage();
        this.symbol             = character.getSymbol();
        this.decorationEmblems  = character.getDecorationEmblems();
        this.updatedAt          = character.getUpdatedAt();

        // 스탯 필터링 및 가공
        List<CharacterInfoDto.StatDto> rawStats = characterInfoDto.getStats();
        List<String> combatTargets = List.of("치명", "특화", "제압", "신속", "인내", "숙련");

        this.combatStats = rawStats.stream()
                .filter(s -> combatTargets.contains(s.getType()))
                .map(s -> new StatResponse(s.getType(), s.getValue()))
                .toList();

        String ap = rawStats.stream().filter(s -> "공격력".equals(s.getType())).findFirst().map(CharacterInfoDto.StatDto::getValue).orElse("0");
        String hp = rawStats.stream().filter(s -> "최대 생명력".equals(s.getType())).findFirst().map(CharacterInfoDto.StatDto::getValue).orElse("0");
        this.baseStats = new BaseStatResponse(ap, hp);

        this.tendencies = characterInfoDto.getTendencies();
        this.decorations = characterInfoDto.getDecorations();

        // 아크 패시브 가공 (툴팁 파싱 로직 호출)
        this.arkPassiveTitle = characterArkPassiveDto.getTitle();
        this.isArkPassive = characterArkPassiveDto.getIsArkPassive();
        this.arkPassivePoints = characterArkPassiveDto.getPoints();
        this.arkPassiveEffects = characterArkPassiveDto.getEffects().stream()
                .map(e -> {
                    // 툴팁 파싱
                    List<EffectDetail> details = DataUtil.parseTooltipForArkPassive(e.getTooltip());

                    // details 가공
                    String title = details.isEmpty() ? "" : details.getFirst().getTitle();
                    String level = details.isEmpty() ? "" : details.getFirst().getLevel();
                    String desc  = details.isEmpty() ? "" : details.getFirst().getDescription();

                    // 3. 평면화된 DTO로 생성
                    return new ArkPassiveEffectResponse(e.getName(), e.getIcon(), title, level, desc);
                })
                .toList();

        // 아크 그리드 가공 (툴팁 파싱 로직 호출)
        this.arkGridSlots = characterArkGridDto.getSlots().stream()
                .map(s -> new ArkGridSlotResponse(s.getIcon(), s.getName(), s.getGrade(), s.getPoint(), DataUtil.parseTooltip(s.getTooltip())))
                .toList();
        this.arkGridEffects = characterArkGridDto.getEffects();

        // 각인 가공
        this.engravingsArkPassiveEffects = DataUtil.parseTooltipForEngravings(characterEngravingsDto.getArkPassiveEffects());

        // 카드 리스트 가공
        this.cards = characterCardsDto.getCardsDTO() == null ? List.of() :
            characterCardsDto.getCardsDTO().stream()
             .map(c -> new CardResponse(c.getName(), c.getIcon(), c.getGrade(), c.getAwakeCount()))
            .toList();

        // 카드 세트 이름, 효과
        this.cardSetName = DataUtil.parseCardSetName(characterCardsDto);
        this.cardSetEffects = DataUtil.parseCardSetEffects(characterCardsDto);

        this.gems = DataUtil.parseGems(characterGemsDto);

        // 캐릭터 장비
        this.equipments = DataUtil.parseEquipmentResponse(characterEquipmentDtoList);
    }

    // Entity,Dto -> Response DTO 변환 (정적 팩토리 메서드)
    public static CharacterInfoResponse from(Character character,
                                             CharacterInfoDto characterInfoDto,
                                             CharacterArkPassiveDto characterArkPassiveDto,
                                             CharacterArkGridDto characterArkGridDto,
                                             CharacterEngravingsDto characterEngravingsDto,
                                             CharacterCardsDto characterCardsDto,
                                             List<CharacterEquipmentDto> characterEquipmentDtoList,
                                             CharacterGemsDto characterGemsDto,
                                             List<CharacterSiblingDto> siblings) {
        return new CharacterInfoResponse(character, characterInfoDto, characterArkPassiveDto, characterArkGridDto, characterEngravingsDto, characterCardsDto, characterEquipmentDtoList, characterGemsDto, siblings);
    }

    @Getter
    public static class StatResponse {
        private final String type;
        private final String value;
        public StatResponse(String type, String value) { this.type = type; this.value = value; }
    }

    @Getter
    public static class BaseStatResponse {
        private final String attackPower;
        private final String maxHp;
        public BaseStatResponse(String attackPower, String maxHp) { this.attackPower = attackPower; this.maxHp = maxHp; }
    }

    @Getter
    public static class ArkPassiveEffectResponse {
        private final String name;
        private final String icon;
        private final String title;
        private final String level;
        private final String description;

        public ArkPassiveEffectResponse(String name, String icon, String title, String level, String description) {
            this.name = name;
            this.icon = icon;
            this.title = title;
            this.level = level;
            this.description = description;
        }
    }

    @Getter
    public static class EffectDetail {
        private final String title;
        private final String level;
        private final String description;

        public EffectDetail(String title, String level, String description) {
            this.title = title; this.level = level; this.description = description;
        }
    }

    @Getter
    public static class ArkGridSlotResponse {
        private final String icon;
        private final String name;
        private final String grade;
        private final String point;
        private final List<String> parsedTooltip;
        public ArkGridSlotResponse(String icon, String name, String grade, String point, List<String> tooltip) {
            this.icon = icon; this.name = name; this.grade = grade; this.point = point; this.parsedTooltip = tooltip;
        }
    }

    @Getter
    public static class CardResponse {
        private final String name;
        private final String image;
        private final String grade;
        private final int awakeCount;
        public CardResponse(String name, String image, String grade, int awakeCount) {
            this.name = name;
            this.image = image;
            this.grade = grade;
            this.awakeCount = awakeCount;
        }
    }

    @Getter
    public static class GemResponse {
        private final Integer slot;
        private final String icon;
        private final Integer level;
        private final String type;
        private final String skillName;
        private final String skillIcon;

        public GemResponse(Integer slot, String icon, Integer level, String type, String skillName, String skillIcon) {
            this.slot = slot;
            this.icon = icon;
            this.level = level;
            this.type = type;
            this.skillName = skillName;
            this.skillIcon = skillIcon;
        }
    }

    // 캐릭터 장비
    @Getter
    public static class EquipmentResponse {
        private final String type;
        private final String name;
        private final String icon;
        private final String grade ;
        private final Integer quality;
        private final Integer petBorder;
        private final String arkPassivePointText;
        private final String mainStatText;
        private final List<AccOptionDetail> accOptions;

        public EquipmentResponse(String type, String name, String icon, String grade, Integer quality, Integer petBorder, String arkPassivePointText, String mainStatText, List<AccOptionDetail> accOptions)  { this.type = type; this.name = name; this.icon = icon; this.grade = grade; this.quality = quality; this.petBorder = petBorder; this.arkPassivePointText = arkPassivePointText; this.mainStatText = mainStatText; this.accOptions = accOptions; }
    }

    /**
     * 악세서리 연마 옵션 및 스톤 각인 상세 객체
     */
    @Getter
    public static class AccOptionDetail {
        private final String optionName; // 예: "낙인력", "구슬동자"
        private final String valueText;  // 예: "+8.00%", "2"
        private final String tierBadge;  // 예: "상", "중", "하" (없으면 null)

        public AccOptionDetail(String optionName, String valueText, String tierBadge) {
            this.optionName = optionName;
            this.valueText = valueText;
            this.tierBadge = tierBadge;
        }
    }
}
