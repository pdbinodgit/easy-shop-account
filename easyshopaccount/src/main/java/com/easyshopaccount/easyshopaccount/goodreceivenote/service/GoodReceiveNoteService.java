package com.easyshopaccount.easyshopaccount.goodreceivenote.service;

import com.easyshopaccount.easyshopaccount.goodreceivenote.dto.GoodReceiveNoteDto;
import com.easyshopaccount.easyshopaccount.goodreceivenote.model.GoodReceiveNote;
import org.springframework.stereotype.Service;

import java.util.List;

public interface GoodReceiveNoteService {
    public GoodReceiveNote save(GoodReceiveNote goodReceiveNote);
    public List<GoodReceiveNoteDto> findAll();
    public GoodReceiveNoteDto findById(long id);
    public GoodReceiveNoteDto findByGrnNumber(String grnNumber);
    public GoodReceiveNoteDto update(GoodReceiveNoteDto dto,long id);

}
