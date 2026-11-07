package com.psi.Bijuli_Workspace.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.dto.ratesetupdto.AmpereRatingDTO;
import com.psi.Bijuli_Workspace.dto.ratesetupdto.BillingSettingsDTO;
import com.psi.Bijuli_Workspace.dto.ratesetupdto.CustomerTypeDTO;
import com.psi.Bijuli_Workspace.dto.ratesetupdto.RateDTO;
import com.psi.Bijuli_Workspace.dto.ratesetupdto.SetupChargeDTO;
import com.psi.Bijuli_Workspace.dto.ratesetupdto.SetupSubchargeDTO;
import com.psi.Bijuli_Workspace.dto.ratesetupdto.VatRuleDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.TransformerDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.ZoneDTO;
import com.psi.Bijuli_Workspace.model.AmpereRating;
import com.psi.Bijuli_Workspace.model.CustomerType;
import com.psi.Bijuli_Workspace.model.Rate;
import com.psi.Bijuli_Workspace.model.RateType;
import com.psi.Bijuli_Workspace.model.SetupCharge;
import com.psi.Bijuli_Workspace.model.SetupSubcharge;
import com.psi.Bijuli_Workspace.model.Transformer;
import com.psi.Bijuli_Workspace.model.Zone;
import com.psi.Bijuli_Workspace.model.VatRule;
import com.psi.Bijuli_Workspace.repository.AmpereRatingRepository;
import com.psi.Bijuli_Workspace.repository.CustomerTypeRepository;
import com.psi.Bijuli_Workspace.repository.RateRepository;
import com.psi.Bijuli_Workspace.repository.SetupChargeRepository;
import com.psi.Bijuli_Workspace.repository.SetupSubchargeRepository;
import com.psi.Bijuli_Workspace.repository.TransformerRepository;
import com.psi.Bijuli_Workspace.repository.ZoneRepository;
import com.psi.Bijuli_Workspace.repository.VatRuleRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class RateSetupService {

    @Autowired
    private AmpereRatingRepository ampereRatingRepository;

    @Autowired
    private CustomerTypeRepository customerTypeRepository;

    @Autowired
    private TransformerRepository transformerRepository;

    @Autowired
    private ZoneRepository zoneRepository;

    @Autowired
    private SetupChargeRepository setupChargeRepository;

    @Autowired
    private SetupSubchargeRepository setupSubchargeRepository;

    @Autowired
    private RateRepository rateRepository;

    @Autowired
    private VatRuleRepository vatRuleRepository;

    // Get all billing settings
    @Transactional(readOnly = true)
    public BillingSettingsDTO getBillingSettings() {
        BillingSettingsDTO settings = new BillingSettingsDTO();
        settings.setAmpereRatings(ampereRatingRepository.findAll().stream()
                .map(this::toAmpereRatingDTO)
                .collect(Collectors.toList()));
        settings.setCustomerTypes(customerTypeRepository.findAll().stream()
                .map(this::toCustomerTypeDTO)
                .collect(Collectors.toList()));
        settings.setTransformers(transformerRepository.findAll().stream()
                .map(this::toTransformerDTO)
                .collect(Collectors.toList()));
        settings.setZones(zoneRepository.findAll().stream()
                .map(this::toZoneDTO)
                .collect(Collectors.toList()));
        settings.setSetupCharges(setupChargeRepository.findAll().stream()
                .map(this::toSetupChargeDTO)
                .collect(Collectors.toList()));
        settings.setSetupSubcharges(setupSubchargeRepository.findAll().stream()
                .map(this::toSetupSubchargeDTO)
                .collect(Collectors.toList()));
        settings.setConsumptionRates(rateRepository.findByRateType(RateType.UNIT_CONSUMPTION).stream()
                .map(this::toRateDTO)
                .collect(Collectors.toList()));
        settings.setPenaltyRates(rateRepository.findByRateType(RateType.PENALTY).stream()
                .map(this::toRateDTO)
                .collect(Collectors.toList()));
        settings.setVatRules(vatRuleRepository.findAll().stream()
                .map(this::toVatRuleDTO)
                .collect(Collectors.toList()));
        return settings;
    }

    // Dedicated method for Ampere Ratings
    @Transactional(readOnly = true)
    public List<AmpereRatingDTO> getAmpereRatings() {
        return ampereRatingRepository.findAll().stream()
                .map(this::toAmpereRatingDTO)
                .collect(Collectors.toList());
    }

    // Dedicated method for Customer Types
    @Transactional(readOnly = true)
    public List<CustomerTypeDTO> getCustomerTypes() {
        return customerTypeRepository.findAll().stream()
                .map(this::toCustomerTypeDTO)
                .collect(Collectors.toList());
    }

    // Dedicated method for Transformers
    @Transactional(readOnly = true)
    public List<TransformerDTO> getTransformers() {
        return transformerRepository.findAll().stream()
                .map(this::toTransformerDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ZoneDTO> getZones() {
        return zoneRepository.findAll().stream()
                .map(this::toZoneDTO)
                .collect(Collectors.toList());
    }

    // Dedicated method for Setup Charges
    @Transactional(readOnly = true)
    public List<SetupChargeDTO> getSetupCharges() {
        return setupChargeRepository.findAll().stream()
                .map(this::toSetupChargeDTO)
                .collect(Collectors.toList());
    }

    // Dedicated method for Setup Subcharges
    @Transactional(readOnly = true)
    public List<SetupSubchargeDTO> getSetupSubcharges() {
        return setupSubchargeRepository.findAll().stream()
                .map(this::toSetupSubchargeDTO)
                .collect(Collectors.toList());
    }

    // Dedicated method for Consumption Rates
    @Transactional(readOnly = true)
    public List<RateDTO> getConsumptionRates() {
        return rateRepository.findByRateType(RateType.UNIT_CONSUMPTION).stream()
                .map(this::toRateDTO)
                .collect(Collectors.toList());
    }

    // Dedicated method for Penalty Rates
    @Transactional(readOnly = true)
    public List<RateDTO> getPenaltyRates() {
        return rateRepository.findByRateType(RateType.PENALTY).stream()
                .map(this::toRateDTO)
                .collect(Collectors.toList());
    }

    // Ampere Rating Operations
    @Transactional
    public AmpereRatingDTO addAmpereRating(String ampereRating) {
        AmpereRating entity = new AmpereRating();
        entity.setAmpereRating(ampereRating);
        return toAmpereRatingDTO(ampereRatingRepository.save(entity));
    }

    @Transactional
    public AmpereRatingDTO updateAmpereRating(Long id, String ampereRating) {
        AmpereRating entity = ampereRatingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ampere Rating not found"));
        entity.setAmpereRating(ampereRating);
        return toAmpereRatingDTO(ampereRatingRepository.save(entity));
    }

    @Transactional
    public void deleteAmpereRating(Long id) {
        ampereRatingRepository.deleteById(id);
    }

    // Customer Type Operations
    @Transactional
    public CustomerTypeDTO addCustomerType(String customerTypeName) {
        CustomerType entity = new CustomerType();
        entity.setCustomerTypeName(customerTypeName);
        return toCustomerTypeDTO(customerTypeRepository.save(entity));
    }

    @Transactional
    public CustomerTypeDTO updateCustomerType(Long id, String customerTypeName) {
        CustomerType entity = customerTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer Type not found"));
        entity.setCustomerTypeName(customerTypeName);
        return toCustomerTypeDTO(customerTypeRepository.save(entity));
    }

    @Transactional
    public void deleteCustomerType(Long id) {
        customerTypeRepository.deleteById(id);
    }

    // Transformer Operations
    @Transactional
    public TransformerDTO addTransformer(String transformerName) {
        Transformer entity = new Transformer();
        entity.setTransformerName(transformerName);
        return toTransformerDTO(transformerRepository.save(entity));
    }

    @Transactional
    public TransformerDTO updateTransformer(Long id, String transformerName) {
        Transformer entity = transformerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transformer not found"));
        entity.setTransformerName(transformerName);
        return toTransformerDTO(transformerRepository.save(entity));
    }

    @Transactional
    public void deleteTransformer(Long id) {
        transformerRepository.deleteById(id);
    }

    // Zone Operations
    @Transactional
    public ZoneDTO addZone(String zoneName) {
        Zone entity = new Zone();
        entity.setZoneName(zoneName);
        return toZoneDTO(zoneRepository.save(entity));
    }

    @Transactional
    public ZoneDTO updateZone(Long id, String zoneName) {
        Zone entity = zoneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Zone not found"));
        entity.setZoneName(zoneName);
        return toZoneDTO(zoneRepository.save(entity));
    }

    @Transactional
    public void deleteZone(Long id) {
        zoneRepository.deleteById(id);
    }

    // Setup Charge Operations
    @Transactional
    public SetupChargeDTO addSetupCharge(String name) {
        SetupCharge entity = new SetupCharge();
        entity.setName(name);
        return toSetupChargeDTO(setupChargeRepository.save(entity));
    }

    @Transactional
    public SetupChargeDTO updateSetupCharge(Long id, String name) {
        SetupCharge entity = setupChargeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Setup Charge not found"));
        rejectSystemDefinedSetupCharge(entity, "rename");
        entity.setName(name);
        return toSetupChargeDTO(setupChargeRepository.save(entity));
    }

    @Transactional
    public void deleteSetupCharge(Long id) {
        SetupCharge entity = setupChargeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Setup Charge not found"));
        rejectSystemDefinedSetupCharge(entity, "delete");
        setupChargeRepository.delete(entity);
    }

    // Setup Subcharge Operations
    @Transactional
    public SetupSubchargeDTO addSetupSubcharge(SetupSubchargeDTO dto) {
        SetupSubcharge entity = new SetupSubcharge();
        entity.setName(dto.getName());
        entity.setAmount(dto.getAmount());
        entity.setSetupCharge(setupChargeRepository.findById(dto.getSetupChargeId())
                .orElseThrow(() -> new RuntimeException("Setup Charge not found")));
        return toSetupSubchargeDTO(setupSubchargeRepository.save(entity));
    }

    @Transactional
    public SetupSubchargeDTO updateSetupSubcharge(Long id, SetupSubchargeDTO dto) {
        SetupSubcharge entity = setupSubchargeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Setup Subcharge not found"));
        entity.setName(dto.getName());
        entity.setAmount(dto.getAmount());
        entity.setSetupCharge(setupChargeRepository.findById(dto.getSetupChargeId())
                .orElseThrow(() -> new RuntimeException("Setup Charge not found")));
        return toSetupSubchargeDTO(setupSubchargeRepository.save(entity));
    }

    @Transactional
    public void deleteSetupSubcharge(Long id) {
        SetupSubcharge subcharge = setupSubchargeRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException("SetupSubcharge not found"));

        SetupCharge parent = subcharge.getSetupCharge();

        if (parent != null) {
            rejectSystemDefinedSetupCharge(parent, "delete its subcharges from");
            parent.getCharges().remove(subcharge);
        }
    }

    private void rejectSystemDefinedSetupCharge(SetupCharge entity, String operation) {
        if (entity.isSystemDefined()) {
            throw new IllegalStateException(
                    "System-defined setup charge '" + entity.getName() + "' cannot " + operation + ".");
        }
    }

    // Rate Operations
    @Transactional
    public RateDTO addRate(RateDTO dto) {
        Rate entity = new Rate();
        entity.setRateType(dto.getRateType());
        entity.setValue(dto.getValue());
        if (dto.getMinThreshold() != null) {
            entity.setMinThreshold(dto.getMinThreshold());
        }
        if (dto.getMaxThreshold() != null) {
            entity.setMaxThreshold(dto.getMaxThreshold());
        }

        System.out.println("Customer Type ID: " + dto.getCustomerType());
        if (dto.getCustomerType() != null) {
            entity.setCustomerType(customerTypeRepository.findById(dto.getCustomerType())
                    .orElseThrow(() -> new RuntimeException("Customer Type not found")));
        } else {
            entity.setCustomerType(null); // <= this line is important
        }

        return toRateDTO(rateRepository.save(entity));
    }

    @Transactional
    public RateDTO updateRate(Long id, RateDTO dto) {
        Rate entity = rateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rate not found"));

        entity.setRateType(dto.getRateType());
        entity.setValue(dto.getValue());

        // Allow clearing thresholds
        entity.setMinThreshold(dto.getMinThreshold());
        entity.setMaxThreshold(dto.getMaxThreshold());

        // Handle customer type safely
        if (dto.getCustomerType() != null) {
            entity.setCustomerType(
                    customerTypeRepository.findById(dto.getCustomerType())
                            .orElseThrow(() -> new RuntimeException("Customer Type not found")));
        } else {
            entity.setCustomerType(null);
        }

        return toRateDTO(rateRepository.save(entity));
    }

    @Transactional
    public void deleteRate(Long id) {
        rateRepository.deleteById(id);
    }

    // VAT Rule Operations
    @Transactional(readOnly = true)
    public List<VatRuleDTO> getVatRules() {
        return vatRuleRepository.findAll().stream()
                .map(this::toVatRuleDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public VatRuleDTO addVatRule(VatRuleDTO dto) {
        VatRule entity = new VatRule();
        applyVatRuleDto(entity, dto);
        return toVatRuleDTO(vatRuleRepository.save(entity));
    }

    @Transactional
    public VatRuleDTO updateVatRule(Long id, VatRuleDTO dto) {
        VatRule entity = vatRuleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("VAT Rule not found"));
        applyVatRuleDto(entity, dto);
        return toVatRuleDTO(vatRuleRepository.save(entity));
    }

    @Transactional
    public void deleteVatRule(Long id) {
        vatRuleRepository.deleteById(id);
    }

    private void applyVatRuleDto(VatRule entity, VatRuleDTO dto) {
        if (dto.getCustomerType() != null) {
            entity.setCustomerType(customerTypeRepository.findById(dto.getCustomerType())
                    .orElseThrow(() -> new RuntimeException("Customer Type not found")));
        } else {
            entity.setCustomerType(null);
        }
        entity.setMinThreshold(dto.getMinThreshold());
        entity.setVatPercent(dto.getVatPercent());
        entity.setActive(dto.getActive() == null || dto.getActive());
    }

    // DTO Conversion Methods
    private AmpereRatingDTO toAmpereRatingDTO(AmpereRating entity) {
        AmpereRatingDTO dto = new AmpereRatingDTO();
        dto.setId(entity.getId());
        dto.setAmpereRating(entity.getAmpereRating());
        return dto;
    }

    private CustomerTypeDTO toCustomerTypeDTO(CustomerType entity) {
        CustomerTypeDTO dto = new CustomerTypeDTO();
        dto.setId(entity.getId());
        dto.setCustomerTypeName(entity.getCustomerTypeName());
        return dto;
    }

    private TransformerDTO toTransformerDTO(Transformer entity) {
        TransformerDTO dto = new TransformerDTO();
        dto.setId(entity.getId());
        dto.setTransformerName(entity.getTransformerName());
        return dto;
    }

    private ZoneDTO toZoneDTO(Zone entity) {
        ZoneDTO dto = new ZoneDTO();
        dto.setId(entity.getId());
        dto.setZoneName(entity.getZoneName());
        return dto;
    }

    private SetupChargeDTO toSetupChargeDTO(SetupCharge entity) {
        SetupChargeDTO dto = new SetupChargeDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        return dto;
    }

    private SetupSubchargeDTO toSetupSubchargeDTO(SetupSubcharge entity) {
        SetupSubchargeDTO dto = new SetupSubchargeDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setAmount(entity.getAmount());
        dto.setSetupChargeId(entity.getSetupCharge().getId());
        return dto;
    }

    private RateDTO toRateDTO(Rate entity) {
        RateDTO dto = new RateDTO();
        dto.setId(entity.getId());
        dto.setRateType(entity.getRateType());
        dto.setValue(entity.getValue());
        dto.setMinThreshold(entity.getMinThreshold());
        dto.setMaxThreshold(entity.getMaxThreshold());

        if (entity.getCustomerType() != null) {
            dto.setCustomerType(entity.getCustomerType().getId());
        } else {
            dto.setCustomerType(null);
        }

        return dto;
    }

    private VatRuleDTO toVatRuleDTO(VatRule entity) {
        VatRuleDTO dto = new VatRuleDTO();
        dto.setId(entity.getId());
        dto.setMinThreshold(entity.getMinThreshold());
        dto.setVatPercent(entity.getVatPercent());
        dto.setActive(entity.isActive());

        if (entity.getCustomerType() != null) {
            dto.setCustomerType(entity.getCustomerType().getId());
        } else {
            dto.setCustomerType(null);
        }

        return dto;
    }

}
