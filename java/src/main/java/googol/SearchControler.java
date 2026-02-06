package googol;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;


import java.rmi.RemoteException;
import java.util.List;


@Controller
public class SearchControler {

    @Autowired
    private GatewayService gatewayService;

    @Autowired
    private GeminiService geminiService;
    
    @GetMapping("/")
    public String index() {
        return "index"; // Nome do template HTML para a página inicial
    }

    

    @GetMapping("/searchWords") 
    public String searchPost() {
        return "searchResults"; // Nome do template HTML para exibir os resultados
    }

    @PostMapping("/search")
    public String search(@RequestParam("url") String url, Model model) {
        try {
            List<String> results = gatewayService.searchWords(url);
            model.addAttribute("results", results);
        } catch (RemoteException e) {
            model.addAttribute("error", "Error while searching: " + e.getMessage());
        }
        return "searchResults"; // Nome do template HTML para exibir os resultados
    }


    @GetMapping("/addUrl")
    public String addUrlForm() {
        return "addUrl"; // Nome do template HTML para o formulário de adição de URL
    }

    @PostMapping("/addUrlToQueue")
    public String addUrlSubmit(@RequestParam("url") String url, Model model) {
        try {
            gatewayService.addUrl(url);
            model.addAttribute("message", "URL added successfully");
        } catch (RemoteException e) {
            model.addAttribute("error", "Error while adding URL: " + e.getMessage());
        }
        return "addUrl"; // Nome do template HTML para exibir a mensagem de sucesso ou erro
    }

    
    @GetMapping("/getStats")
    public String GetStats() {
        return "stats"; // Nome do template HTML para exibir as estatísticas
    }

    @PostMapping("/api/gerar")
    public String gerar(@RequestParam(defaultValue = "Escreve um poema sobre o mar.") String prompt) {
        try {
            System.out.println(geminiService.gerarTexto(prompt)); 
            return "index";
        } catch (Exception e) {
            return "Erro: " + e.getMessage();
        }
    }
}
