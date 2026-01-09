package com.psi.Bijuli_Workspace.service;

import com.psi.Bijuli_Workspace.dto.additional_report.MeterRankingDTO;
import com.psi.Bijuli_Workspace.dto.additional_report.MeterRankingFlatDTO;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class MeterRankingService {

    private final MeterReadingChargeRepository repository;

    public MeterRankingService(MeterReadingChargeRepository repository) {
        this.repository = repository;
    }

    public Map<String, Object> getMeterRanking(int year, int month) {

        List<MeterRankingFlatDTO> data =
                repository.fetchRankingData(year, month);

        Map<String, Object> result = new LinkedHashMap<>();

        for (MeterRankingFlatDTO row : data) {

            result
                // Transformer
                .computeIfAbsent(row.getTransformerName(), k -> new LinkedHashMap<String, Object>());

            Map<String, Object> transformerMap =
                    (Map<String, Object>) result.get(row.getTransformerName());

            // Customer Type
            transformerMap
                .computeIfAbsent(row.getCustomerType(), k -> new LinkedHashMap<String, List<MeterRankingDTO>>());

            Map<String, List<MeterRankingDTO>> customerTypeMap =
                    (Map<String, List<MeterRankingDTO>>) transformerMap.get(row.getCustomerType());

            // Ampere Rating
            customerTypeMap
                .computeIfAbsent(row.getAmpereRating(), k -> new ArrayList<>());

            List<MeterRankingDTO> ampereList =
                    customerTypeMap.get(row.getAmpereRating());

            int sn = ampereList.size() + 1;

            ampereList.add(
                new MeterRankingDTO(
                    sn,
                    row.getCustomerName(),
                    row.getCustomerNo(),
                    row.getCustomerType(),
                    row.getAmpereRating(),
                    row.getMeterSerial(),
                    row.getConsumptionUnits()
                )
            );
        }

        return result;
    }
}
