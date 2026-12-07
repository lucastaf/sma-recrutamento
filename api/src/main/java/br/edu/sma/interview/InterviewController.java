package br.edu.sma.interview;

import br.edu.sma.interview.InterviewDtos.InterviewDoneInput;
import br.edu.sma.interview.InterviewDtos.InterviewView;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/interviews")
public class InterviewController {
    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @GetMapping
    public List<InterviewView> agenda() {
        return interviewService.agenda();
    }

    @PatchMapping("/{interviewId}")
    public InterviewView setDone(@PathVariable Integer interviewId, @Valid @RequestBody InterviewDoneInput input) {
        return interviewService.setDone(interviewId, input.done());
    }
}
