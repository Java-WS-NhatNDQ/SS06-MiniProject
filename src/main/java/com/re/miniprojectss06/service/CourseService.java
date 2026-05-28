package com.re.miniprojectss06.service;

import com.re.miniprojectss06.dto.CourseRequestDTO;
import com.re.miniprojectss06.dto.CourseResponseDTO;
import com.re.miniprojectss06.entity.Course;
import com.re.miniprojectss06.exception.ResourceNotFoundException;
import com.re.miniprojectss06.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

@Service
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private FileStorageService fileStorageService;

    public Page<CourseResponseDTO> getAll(Pageable pageable) {
        return courseRepository.findAll(pageable).map(this::toResponse);
    }

    public CourseResponseDTO getById(Long id) {
        Course c = courseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + id));
        return toResponse(c);
    }

    public CourseResponseDTO create(CourseRequestDTO dto) {
        Course c = new Course(dto.getName(), dto.getDescription(), dto.getPrice());
        c = courseRepository.save(c);
        return toResponse(c);
    }

    @Transactional
    public CourseResponseDTO update(Long id, CourseRequestDTO dto) {
        Course c = courseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + id));
        c.setName(dto.getName());
        c.setDescription(dto.getDescription());
        c.setPrice(dto.getPrice());
        // keep imageUrl unchanged
        return toResponse(courseRepository.save(c));
    }

    @Transactional
    public CourseResponseDTO patch(Long id, CourseRequestDTO dto) {
        Course c = courseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + id));
        if (dto.getName() != null) c.setName(dto.getName());
        if (dto.getDescription() != null) c.setDescription(dto.getDescription());
        if (dto.getPrice() != null) c.setPrice(dto.getPrice());
        return toResponse(courseRepository.save(c));
    }

    @Transactional
    public void delete(Long id) {
        Course c = courseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + id));
        // delete image file if present
        if (c.getImageUrl() != null) {
            fileStorageService.deleteFile(c.getImageUrl());
        }
        courseRepository.delete(c);
    }

    @Transactional
    public CourseResponseDTO uploadImage(Long id, MultipartFile file) throws IOException {
        Course c = courseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + id));
        // delete old
        if (c.getImageUrl() != null) {
            fileStorageService.deleteFile(c.getImageUrl());
        }
        String filename = fileStorageService.storeFile(file);
        c.setImageUrl(filename);
        return toResponse(courseRepository.save(c));
    }

    @Transactional
    public void deleteImage(Long id) {
        Course c = courseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + id));
        if (c.getImageUrl() == null) {
            throw new IllegalArgumentException("Course has no image");
        }
        fileStorageService.deleteFile(c.getImageUrl());
        c.setImageUrl(null);
        courseRepository.save(c);
    }

    private CourseResponseDTO toResponse(Course c) {
        return new CourseResponseDTO(c.getId(), c.getName(), c.getDescription(), c.getPrice(), c.getImageUrl());
    }
}

