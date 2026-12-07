package br.edu.sma.controller;

import br.edu.sma.dto.PatchScheduleRequest;
import br.edu.sma.dto.ScheduleItem;
import br.edu.sma.service.QueryService;
import br.edu.sma.service.SchedulingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ScheduleController {
    private final QueryService queryService;
    private final SchedulingService schedulingService;

    public ScheduleController(QueryService queryService, SchedulingService schedulingService) {
        this.queryService = queryService;
        this.schedulingService = schedulingService;
    }

    @GetMapping("/schedules")
    public List<ScheduleItem> list() {
        return queryService.listSchedules();
    }

    @PatchMapping("/schedules/{id}")
    public ScheduleItem patch(@PathVariable Integer id, @Valid @RequestBody PatchScheduleRequest request) {
        return QueryService.toItem(schedulingService.markDone(id, request.done()));
    }
}
