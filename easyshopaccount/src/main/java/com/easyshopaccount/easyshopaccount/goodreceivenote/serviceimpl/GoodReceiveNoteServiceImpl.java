package com.easyshopaccount.easyshopaccount.goodreceivenote.serviceimpl;

import com.easyshopaccount.easyshopaccount.customexception.ESAException;
import com.easyshopaccount.easyshopaccount.goodreceivenote.dto.GoodReceiveNoteDto;
import com.easyshopaccount.easyshopaccount.goodreceivenote.model.GoodReceiveNote;
import com.easyshopaccount.easyshopaccount.goodreceivenote.repository.GoodReceiveNoteRepository;
import com.easyshopaccount.easyshopaccount.goodreceivenote.service.GoodReceiveNoteService;
import com.easyshopaccount.easyshopaccount.goodreceivenotedetails.dto.GrnDetailsDto;
import com.easyshopaccount.easyshopaccount.goodreceivenotedetails.model.GrnDetails;
import com.easyshopaccount.easyshopaccount.product.model.ProductInfo;
import com.easyshopaccount.easyshopaccount.product.repository.ProductInfoRepository;
import com.easyshopaccount.easyshopaccount.vendor.model.VendorInfo;
import com.easyshopaccount.easyshopaccount.vendor.repository.VendorInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
@Service
public class GoodReceiveNoteServiceImpl implements GoodReceiveNoteService {
   @Autowired
    GoodReceiveNoteRepository goodReceiveNoteRepository;
   @Autowired
    VendorInfoRepository vendorInfoRepository;
   @Autowired
    ProductInfoRepository productInfoRepository;

    @Override
@Transactional(rollbackFor = Exception.class)
    public GoodReceiveNote save(GoodReceiveNote goodReceiveNote) {
        Random random=new Random();
        int number=random.nextInt(1000);
        String grnNumber="GRN-"+number;
        if (goodReceiveNoteRepository.existsByGRNNumber(grnNumber)){
            throw new ESAException("Good Receive Note  number is already exist.", HttpStatus.BAD_REQUEST,400);
        }
        Optional<VendorInfo> vendorInfo=vendorInfoRepository.findById(goodReceiveNote.getVendorInfo().getId());
        if (!vendorInfo.isPresent()){
            throw new ESAException("Vendor does not exist.",HttpStatus.BAD_REQUEST,400);
        }
        BigDecimal amount =BigDecimal.ZERO;
        GoodReceiveNote note =new GoodReceiveNote();
        note.setDate(LocalDate.now());
        note.setGRNNumber(grnNumber);
        note.setVendorInfo(vendorInfo.get());
        note.setDate(goodReceiveNote.getDate());
        note.setDate(LocalDate.now());
        List<GrnDetails> grnDetailsList=new ArrayList<>();
        for (GrnDetails details: goodReceiveNote.getGrnDetailsList()){
            GrnDetails d=new GrnDetails();
            d.setGrnNumber(grnNumber);
            d.setQuantity(details.getQuantity());
            d.setPrice(details.getPrice());
            d.setQuantity(details.getQuantity());
            amount=amount.add(d.getPrice());
            Optional<ProductInfo> product=productInfoRepository.findById(details.getProductInfo().getId());
            if (!product.isPresent()){
                throw new ESAException("Product does not exist.",HttpStatus.BAD_REQUEST,400);

            }
            product.get().setQuantity((int) (product.get().getQuantity()+details.getQuantity()));
            d.setProductInfo(product.get());
            grnDetailsList.add(d);
        }
        note.setTotalAmount(amount);
        note.setGrnDetailsList(grnDetailsList);
        return goodReceiveNoteRepository.save(note);
    }

    @Override
    public List<GoodReceiveNoteDto> findAll() {
        List<GoodReceiveNote> goodReceiveNoteList=goodReceiveNoteRepository.findAll();
        List<GoodReceiveNoteDto> dtoList=new ArrayList<>();
        for (GoodReceiveNote note:goodReceiveNoteList){
            dtoList.add(entityToDto(note));
        }
        return dtoList;
    }

    @Override
    public GoodReceiveNoteDto findById(long id) {
        Optional<GoodReceiveNote> note=goodReceiveNoteRepository.findById(id);
        if (!note.isPresent()){
           throw new ESAException("Good Receive Note is not exist.", HttpStatus.BAD_REQUEST,400);
        }
        return entityToDto(note.get());
    }

    @Override
    public GoodReceiveNoteDto findByGrnNumber(String grnNumber) {
        Optional<GoodReceiveNote> optionalGoodReceiveNote=goodReceiveNoteRepository.findByGRNNumber(grnNumber);
        if (!optionalGoodReceiveNote.isPresent()){
            throw new ESAException("Good Receive note is not exist for this GRN Number",HttpStatus.BAD_REQUEST,400);
        }
        return entityToDto(optionalGoodReceiveNote.get());
    }

    @Override
    public GoodReceiveNoteDto update(GoodReceiveNoteDto dto, long id) {
        return null;
    }

    public GoodReceiveNoteDto entityToDto(GoodReceiveNote note){
        GoodReceiveNoteDto dto=new GoodReceiveNoteDto();
        dto.setId(note.getId());
        dto.setGRNNumber(note.getGRNNumber());
        dto.setVendorInfo(note.getVendorInfo());
        List<GrnDetailsDto> grnDetailsDtos=new ArrayList<>();
        for (GrnDetails details:note.getGrnDetailsList()){
            GrnDetailsDto grnDetailsDto=new GrnDetailsDto();
            grnDetailsDto.setGrnNumber(details.getGrnNumber());
            grnDetailsDto.setId(details.getId());
            grnDetailsDto.setGrnNumber(note.getGRNNumber());

            grnDetailsDto.setPrice(details.getPrice());
            grnDetailsDto.setProductInfo(details.getProductInfo());
            grnDetailsDto.setQuantity(details.getQuantity());
            grnDetailsDtos.add(grnDetailsDto);
        }
        dto.setTotalAmount(note.getTotalAmount());
        dto.setGrnDetailsDtos(grnDetailsDtos);
        return dto;
    }

    public GoodReceiveNote dtoToEntity(GoodReceiveNoteDto dto) {

        GoodReceiveNote note = new GoodReceiveNote();

        BigDecimal totalAmount = BigDecimal.ZERO;

        note.setId(dto.getId());
        note.setGRNNumber(dto.getGRNNumber());
        note.setVendorInfo(dto.getVendorInfo());

        List<GrnDetails> grnDetailsList = new ArrayList<>();

        for (GrnDetailsDto details : dto.getGrnDetailsDtos()) {

            GrnDetails grn = new GrnDetails();

            grn.setId(details.getId());
            grn.setGrnNumber(dto.getGRNNumber());
            grn.setPrice(details.getPrice());
            grn.setProductInfo(details.getProductInfo());
            grn.setQuantity(details.getQuantity());

            // Calculate total amount
            BigDecimal amount = details.getPrice()
                    .multiply(BigDecimal.valueOf(details.getQuantity()));

            totalAmount = totalAmount.add(amount);

            grnDetailsList.add(grn);
        }

        note.setTotalAmount(totalAmount);
        note.setGrnDetailsList(grnDetailsList);

        return note;
    }
}
