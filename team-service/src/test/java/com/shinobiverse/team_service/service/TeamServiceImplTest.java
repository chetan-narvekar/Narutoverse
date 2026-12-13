package com.shinobiverse.team_service.service;

import com.shinobiverse.team_service.dto.request.CreateTeamRequest;
import com.shinobiverse.team_service.dto.response.TeamResponse;
import com.shinobiverse.team_service.entity.Team;
import com.shinobiverse.team_service.enums.TeamRank;
import com.shinobiverse.team_service.enums.TeamStatus;
import com.shinobiverse.team_service.mapper.TeamMapper;
import com.shinobiverse.team_service.service.impl.ShinobiLookupService;
import com.shinobiverse.team_service.service.impl.TeamCommandService;
import com.shinobiverse.team_service.service.impl.TeamServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeamServiceImplTest {

    @Mock
    private TeamCommandService teamCommandService;

    @Mock
    private ShinobiLookupService shinobiLookupService;

    @Mock
    private TeamMapper teamMapper;

    @InjectMocks
    private TeamServiceImpl teamService;

    private UUID leaderId;
    private UUID teamId;

    @BeforeEach
    void setUp() {
        leaderId = UUID.randomUUID();
        teamId = UUID.randomUUID();
    }

}
