package bg.softuni.vetcare.service;

import bg.softuni.vetcare.entity.Pet;
import bg.softuni.vetcare.exception.ResourceNotFoundException;
import bg.softuni.vetcare.repository.AppointmentRepository;
import bg.softuni.vetcare.repository.MedicalRecordRepository;
import bg.softuni.vetcare.repository.PetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class PetService {

    private static final Logger logger =
            LoggerFactory.getLogger(PetService.class);

    private final PetRepository petRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;

    public PetService(PetRepository petRepository,
                      AppointmentRepository appointmentRepository,
                      MedicalRecordRepository medicalRecordRepository) {
        this.petRepository = petRepository;
        this.appointmentRepository = appointmentRepository;
        this.medicalRecordRepository = medicalRecordRepository;
    }

    @CacheEvict(value = "pets", key = "#pet.owner.id")
    public Pet addPet(Pet pet) {
        Pet savedPet = petRepository.save(pet);
        logger.info("Pet added: {}", savedPet.getName());
        return savedPet;
    }

    @Cacheable(value = "pets", key = "#ownerId")
    public List<Pet> getPetsByOwner(UUID ownerId) {
        return petRepository.findByOwnerId(ownerId);
    }

    public Pet getPetById(UUID id) {
        return petRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Любимецът не е намерен."));
    }

    @Transactional
    @CacheEvict(value = "pets", allEntries = true)
    public void deletePet(UUID id) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Любимецът не е намерен."));

        appointmentRepository.deleteByPetId(id);
        medicalRecordRepository.deleteByPetId(id);
        petRepository.delete(pet);

        logger.info("Pet deleted: {}", id);
    }
}