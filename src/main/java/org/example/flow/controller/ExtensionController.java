package org.example.flow.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.flow.dto.CustomExtensionRequest;
import org.example.flow.dto.ExtensionListResponse;
import org.example.flow.dto.ExtensionResponse;
import org.example.flow.exception.ExtensionException;
import org.example.flow.service.ExtensionService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 확장자 관리 컨트롤러
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class ExtensionController {

    private final ExtensionService extensionService;

    /**
     * 메인 페이지
     */
    @GetMapping("/")
    public String index(Model model) {
        ExtensionListResponse response = extensionService.getAllExtensions();
        model.addAttribute("extensions", response);
        model.addAttribute("request", new CustomExtensionRequest());
        return "index";
    }

    /**
     * 고정 확장자 차단 상태 토글
     */
    @PostMapping("/api/extensions/fixed/{id}/toggle")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> toggleFixedExtension(@PathVariable Long id) {
        try {
            extensionService.toggleFixedExtension(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "차단 상태가 변경되었습니다");
            return ResponseEntity.ok(response);
        } catch (ExtensionException e) {
            log.error("고정 확장자 토글 실패", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 커스텀 확장자 추가
     */
    @PostMapping("/api/extensions/custom")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addCustomExtension(
            @Valid @RequestBody CustomExtensionRequest request,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", bindingResult.getAllErrors().get(0).getDefaultMessage());
            return ResponseEntity.badRequest().body(response);
        }

        try {
            ExtensionResponse extensionResponse = extensionService.addCustomExtension(request);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "확장자가 추가되었습니다");
            response.put("data", extensionResponse);
            return ResponseEntity.ok(response);
        } catch (ExtensionException e) {
            log.error("커스텀 확장자 추가 실패", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 커스텀 확장자 삭제
     */
    @DeleteMapping("/api/extensions/custom/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteCustomExtension(@PathVariable Long id) {
        try {
            extensionService.deleteCustomExtension(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "확장자가 삭제되었습니다");
            return ResponseEntity.ok(response);
        } catch (ExtensionException e) {
            log.error("커스텀 확장자 삭제 실패", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 전체 예외 핸들러
     */
    @ExceptionHandler(Exception.class)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> handleException(Exception e) {
        log.error("예외 발생", e);
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "서버 오류가 발생했습니다");
        return ResponseEntity.internalServerError().body(response);
    }
}
