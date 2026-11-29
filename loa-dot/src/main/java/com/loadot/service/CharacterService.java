package com.loadot.service;

import com.loadot.dto.*;
import com.loadot.dto.response.CharacterInfoResponse;
import com.loadot.entity.Character;
import com.loadot.entity.CharacterHistory;
import com.loadot.repository.CharacterHistoryRepository;
import com.loadot.repository.CharacterRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;
import java.util.Comparator;

@Service
@RequiredArgsConstructor
public class CharacterService {

    private final WebClient lostarkWebClient;
    private final CharacterRepository characterRepository;
    private final CharacterHistoryRepository characterHistoryRepository;

    /**
     * 캐릭터 히스토리 가져오기
     * @param characterName 검색할 캐릭터 닉네임
     */
    @Transactional
    public CharacterInfoResponse getAndSaveCharacter(String characterName) {
        // 로스트아크 API 호출 (캐릭터 정보 가져오기)
        CharacterInfoDto characterInfodto = lostarkWebClient.get()
                .uri("/armories/characters/" + characterName + "/profiles")
                .retrieve()
                .bodyToMono(CharacterInfoDto.class)
                .block();

        if (characterInfodto == null) {
            throw new RuntimeException("캐릭터 정보를 찾을 수 없습니다.");
        }

        // 로스트아크 API 호출 (캐릭터 장비 가져오기)
        List<CharacterEquipmentDto> characterEquipmentList = lostarkWebClient.get()
                .uri("/armories/characters/" + characterName + "/equipment")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<CharacterEquipmentDto>>() {})
                .block();

        List<CharacterSiblingDto> siblings;
        try {
            List<CharacterSiblingDto> response = lostarkWebClient.get()
                    .uri("/characters/" + characterName + "/siblings")
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<CharacterSiblingDto>>() {})
                    .block();
            siblings = response == null ? List.of() : response.stream()
                    .sorted(Comparator.comparingDouble(CharacterService::itemLevelValue).reversed())
                    .toList();
        } catch (Exception ignored) {
            siblings = List.of();
        }

        // 로스트아크 API 호출 (캐릭터 아크패시브 가져오기)
        CharacterArkPassiveDto characterArkPassivedto = lostarkWebClient.get()
                .uri("/armories/characters/" + characterName + "/arkpassive")
                .retrieve()
                .bodyToMono(CharacterArkPassiveDto.class)
                .block();

        // 로스트아크 API 호출 (캐릭터 아크그리드 가져오기)
        CharacterArkGridDto characterArkGridDto = lostarkWebClient.get()
                .uri("/armories/characters/" + characterName + "/arkgrid")
                .retrieve()
                .bodyToMono(CharacterArkGridDto.class)
                .block();

        // 로스트아크 API 호출 (캐릭터 각인 가져오기)
        CharacterEngravingsDto characterEngravingsDto = lostarkWebClient.get()
                .uri("/armories/characters/" + characterName + "/engravings")
                .retrieve()
                .bodyToMono(CharacterEngravingsDto.class)
                .block();

        // 로스트아크 API 호출 (캐릭터 카드 가져오기)
        CharacterCardsDto characterCardsDto = lostarkWebClient.get()
                .uri("/armories/characters/" + characterName + "/cards")
                .retrieve()
                .bodyToMono(CharacterCardsDto.class)
                .block();

        // 로스트아크 API 호출 (캐릭터 보석 가져오기)
        CharacterGemsDto characterGemsDto = lostarkWebClient.get()
                .uri("/armories/characters/" + characterName + "/gems")
                .retrieve()
                .bodyToMono(CharacterGemsDto.class)
                .onErrorResume(WebClientResponseException.NotFound.class, error -> Mono.empty())
                .block();

        // DB에서 기존 캐릭터 확인 (없으면 신규 생성, 있으면 업데이트)
        Character character = characterRepository.findByCharacterName(characterName)
                .map(existing -> existing.update(characterInfodto))
                .orElseGet(() -> characterRepository.save(new Character(characterInfodto)));

        // 캐릭터 히스토리 테이블에 저장
        this.recordCharacterHistory(character);

        // Entity -> Response DTO 변환 후 반환
        return CharacterInfoResponse.from(character, characterInfodto, characterArkPassivedto, characterArkGridDto, characterEngravingsDto, characterCardsDto, characterEquipmentList, characterGemsDto, siblings);
    }

    private static double itemLevelValue(CharacterSiblingDto sibling) {
        if (sibling.getItemAvgLevel() == null) return 0;
        try {
            return Double.parseDouble(sibling.getItemAvgLevel().replace(",", ""));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    /**
     * 캐릭터 히스토리 저장
     * @param character 검색된 현재 캐릭터 엔티티
     */
    private void recordCharacterHistory(Character character) {
        Optional<CharacterHistory> latestHistory = characterHistoryRepository.findTop1ByCharacterOrderByRecordedAtDesc(character);
        Double maxCombatPowerResult = characterHistoryRepository.findMaxCombatPowerByCharacter(character);
        Double maxCombatPower = (maxCombatPowerResult != null) ? maxCombatPowerResult : 0.0;

        boolean isLevelChanged = latestHistory.isEmpty() || !latestHistory.get().getItemAvgLevelDouble().equals(character.getItemAvgLevelDouble());
        boolean isCombatPowerNewRecord = character.getCombatPowerDouble() > maxCombatPower;

        if (isLevelChanged || isCombatPowerNewRecord) {
            Double combatPowerToRecord = Math.max(character.getCombatPowerDouble(), maxCombatPower);
            characterHistoryRepository.save(new CharacterHistory(character, character.getItemAvgLevelDouble(), combatPowerToRecord));
        }
    }
}
