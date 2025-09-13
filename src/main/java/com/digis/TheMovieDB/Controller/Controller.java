package com.digis.TheMovieDB.Controller;

import java.util.HashMap;
import java.util.Map;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.view.RedirectView;

@org.springframework.stereotype.Controller
@RequestMapping("Index")
public class Controller {

    @GetMapping()
    public String Inicio() {
        return "Index";
    }

    @GetMapping("/Login")
    public String Login() {
        return "Login";
    }

//    @GetMapping("/Login/generar")
//    public RedirectView generaToken() {
//        RestTemplate restTemplate = new RestTemplate();
//        ResponseEntity<Map<String, Object>> responseEntity = restTemplate.exchange(
//                "https://api.themoviedb.org/3/authentication/token/new?api_key=1145e2a3ff303aeb85e525cf8b3f8c50",
//                HttpMethod.GET,
//                HttpEntity.EMPTY,
//                new ParameterizedTypeReference<Map<String, Object>>() {
//        });
//
//        if (responseEntity.getStatusCode() == HttpStatus.OK) {
//
//            Map<String, Object> body = responseEntity.getBody();
//            if (body != null && Boolean.TRUE.equals(body.get("success"))) {
//
//            }
//        }
//        return new RedirectView("/Login");
//
//    }
    
    @PostMapping("/Login/generar")
    public ResponseEntity<?> crearSesionConLogin(@RequestParam String username,
            @RequestParam String password) {
        RestTemplate restTemplate = new RestTemplate();
        String apiKey = "1145e2a3ff303aeb85e525cf8b3f8c50";

        try {
            // Paso 1: Crear token
            String tokenUrl = "https://api.themoviedb.org/3/authentication/token/new?api_key=" + apiKey;
            ResponseEntity<Map<String, Object>> tokenResponse = restTemplate.exchange(
                    tokenUrl,
                    HttpMethod.GET,
                    HttpEntity.EMPTY,
                    new ParameterizedTypeReference<Map<String, Object>>() {
            });
            //is2xxSuccessful() Verifica fue true
            if (!tokenResponse.getStatusCode().is2xxSuccessful() || tokenResponse.getBody() == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error creando token");
            }

            String reqToken = (String) tokenResponse.getBody().get("request_token");//Extrae el valor asociado a la clave

            // Paso 2: Validar token con login
            String validateUrl = "https://api.themoviedb.org/3/authentication/token/validate_with_login?api_key=" + apiKey;
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            
            //Map<String, String>
            //Es una estructura que asocia claves con valores
            Map<String, String> validateBody = new HashMap<>();
            validateBody.put("username", username);
            validateBody.put("password", password);
            validateBody.put("request_token", reqToken);

            HttpEntity<Map<String, String>> validateRequest = new HttpEntity<>(validateBody, headers);
            ResponseEntity<Map<String, Object>> validateResponse = restTemplate.exchange(
                    validateUrl,
                    HttpMethod.POST,
                    validateRequest,
                    new ParameterizedTypeReference<Map<String, Object>>() {
            }); 

            if (!validateResponse.getStatusCode().is2xxSuccessful() || validateResponse.getBody() == null || !Boolean.TRUE.equals(validateResponse.getBody().get("success"))) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Error validando login");
            }

            // Paso 3: Crear sesión
            String sessionUrl = "https://api.themoviedb.org/3/authentication/session/new?api_key=" + apiKey;
            Map<String, String> sessionBody = new HashMap<>();
            sessionBody.put("request_token", reqToken);

            HttpEntity<Map<String, String>> sessionRequest = new HttpEntity<>(sessionBody, headers);
            ResponseEntity<Map<String, Object>> sessionResponse = restTemplate.exchange(
                    sessionUrl,
                    HttpMethod.POST,
                    sessionRequest,
                    new ParameterizedTypeReference<Map<String, Object>>() {
            });

            if (!sessionResponse.getStatusCode().is2xxSuccessful() || sessionResponse.getBody() == null || !Boolean.TRUE.equals(sessionResponse.getBody().get("success"))) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error creando sesión");
            }

            String sessionId = (String) sessionResponse.getBody().get("session_id");

            return ResponseEntity.ok(Map.of("session_id", sessionId));

        } catch (HttpClientErrorException.Unauthorized e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("username o password son incorrectos");
        }
    }

}
