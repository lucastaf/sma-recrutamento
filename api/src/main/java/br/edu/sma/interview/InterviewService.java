package br.edu.sma.interview;

import br.edu.sma.interview.InterviewDtos.CandidateRef;
import br.edu.sma.interview.InterviewDtos.InterviewView;
import br.edu.sma.interview.InterviewDtos.OpeningRef;
import br.edu.sma.shared.BusinessTime;
import br.edu.sma.shared.error.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InterviewService {
    private final InterviewRepository interviews;

    public InterviewService(InterviewRepository interviews) {
        this.interviews = interviews;
    }

    @Transactional(readOnly = true)
    public List<InterviewView> agenda() {
        return interviews.findAllForAgenda().stream().map(InterviewService::toView).toList();
    }

    @Transactional
    public InterviewView setDone(Integer interviewId, boolean done) {
        Interview interview = interviews.findById(interviewId)
                .orElseThrow(() -> new NotFoundException("Entrevista não encontrada: " + interviewId));
        interview.setDone(done);
        return toView(interview);
    }

    private static InterviewView toView(Interview interview) {
        var candidate = interview.getCandidate();
        var opening = interview.getOpening();
        return new InterviewView(interview.getId(), BusinessTime.toLocal(interview.getScheduledAt()),
                BusinessTime.toLocal(interview.endsAt()), interview.isDone(),
                new CandidateRef(candidate.getId(), candidate.getName(), candidate.getEmail()),
                new OpeningRef(opening.getId(), opening.getTitle()));
    }
}
