package com.example.demo.service.logService;

import com.example.demo.dto.log.LogResumo;

import java.util.Comparator;

public class OrdenarPorDataHoraDescrescente implements Comparator<LogResumo> {

    @Override
    public int compare(LogResumo primeiro, LogResumo segundo) {
        return segundo.dataHora().compareTo(primeiro.dataHora());
    }

}