package br.edu.sma.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Rotas do React Router: recarregar a página devolve o index.html da SPA. */
@Controller
public class SpaForwardController {

    @GetMapping({"/curriculos", "/agendamentos", "/comunicacoes", "/responder"})
    public String spa() {
        return "forward:/index.html";
    }
}
