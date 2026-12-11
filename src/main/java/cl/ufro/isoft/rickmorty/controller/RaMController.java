package cl.ufro.isoft.rickmorty.controller;

import cl.ufro.isoft.rickmorty.service.ApiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class RaMController {
    private final ApiService service;

    public RaMController(ApiService apiService){
        this.service = apiService;
    }

    @GetMapping("/characters/lost")
    public ResponseEntity<?> desafio1(){
        return null;
    }

    @GetMapping("/characters/species-dominance/{species}")
    public ResponseEntity<Object> desafio2(@PathVariable String species){
        return service.dominanciaPorEspecie(species);
    }

    @GetMapping("/locations/{id}/census")
    public ResponseEntity<?> desafio3(@PathVariable String id){
        return null;
    }

    @GetMapping("/episodes/season/{season}")
    public ResponseEntity<?> desafio4(@PathVariable String season){
        return null;
    }
}
