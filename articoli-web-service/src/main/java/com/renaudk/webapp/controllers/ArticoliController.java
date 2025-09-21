package com.renaudk.webapp.controllers;

import java.time.LocalDate;
import java.util.List;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.renaudk.webapp.dtos.ArticoliDto;
import com.renaudk.webapp.dtos.InfoMsg;
import com.renaudk.webapp.entities.Articoli;
import com.renaudk.webapp.exceptions.BindingException;
import com.renaudk.webapp.exceptions.DuplicateException;
import com.renaudk.webapp.exceptions.ErrorResponse;
import com.renaudk.webapp.exceptions.NotFoundException;
import com.renaudk.webapp.services.ArticoliService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.SneakyThrows;
import lombok.extern.java.Log;

@RestController
@RequestMapping("api/articoli")
@Log
@Tag(name = "ArticoliController", description = "Controller Operazioni di Gestione Dati Articoli")
public class ArticoliController 
{
	@Autowired
	private ArticoliService articoliService;
	
	@Autowired
	private ResourceBundleMessageSource errMessage;
	
	@Operation(summary = "Ricerca l'articolo per BARCODE", description = "Restituisce i dati dell'articolo in formato JSON", 
			tags = { "ArticoliDto" })
	  @ApiResponses(value = {
	      @ApiResponse(responseCode = "200", description = "L'articolo cercato è stato trovato!", 
	    		content = @Content(mediaType = "application/json", schema = @Schema(implementation = ArticoliDto.class))),
	      @ApiResponse(responseCode = "401", description = "Utente non AUTENTICATO", content = @Content),
	      @ApiResponse(responseCode = "403", description = "Utente Non AUTORIZZATO ad accedere alle informazioni", content = @Content),
	      @ApiResponse(responseCode = "404", description = "L'articolo cercato NON è stato trovato!", 
	      		content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))) }) 
	@GetMapping(value = "/cerca/barcode/{ean}", produces = "application/json")
	@SneakyThrows
	public ResponseEntity<ArticoliDto> listArtByEan(@Parameter(description = "Barcode Articolo", required = true) 
		@PathVariable("ean") String Ean)
	{
		log.info(String.format("****** Otteniamo l'articolo con barcode %s *******", Ean));
		
		ArticoliDto articolo = articoliService.SelByBarcode(Ean);
		
		if (articolo == null)
		{
			String ErrMsg = String.format("Il barcode %s non e' stato trovato!", Ean);
			
			log.warning(ErrMsg);
			
			throw new NotFoundException(ErrMsg);
		}
		
		return new ResponseEntity<ArticoliDto>(articolo, HttpStatus.OK);
	}
	
	@Operation(summary = "Ricerca l'articolo per CODICE", description = "Restituisce i dati dell'articolo in formato JSON", tags = { "ArticoliDto" })
	  @ApiResponses(value = {
	      @ApiResponse(responseCode = "200", description = "L'articolo cercato è stato trovato!", content = @Content(schema = @Schema(implementation = ArticoliDto.class))),
	      @ApiResponse(responseCode = "401", description = "Utente non AUTENTICATO", content = @Content),
	      @ApiResponse(responseCode = "403", description = "Utente Non AUTORIZZATO ad accedere alle informazioni", content = @Content),
	      @ApiResponse(responseCode = "404", description = "L'articolo cercato NON è stato trovato!", content = @Content) }) 
	@GetMapping(value = "/cerca/codice/{codart}", produces = "application/json")
	@SneakyThrows
	public ResponseEntity<ArticoliDto> listArtByCodArt(@PathVariable("codart") String CodArt)	
	{
		log.info("****** Otteniamo l'articolo con codice " + CodArt + " *******");
		
		ArticoliDto articolo = articoliService.SelByCodArt(CodArt);
		
		if (articolo == null)
		{
			String ErrMsg = String.format("L'articolo con codice %s non e' stato trovato!", CodArt);
			
			log.warning(ErrMsg);
			
			throw new NotFoundException(ErrMsg);
		}
		
		return new ResponseEntity<ArticoliDto>(articolo, HttpStatus.OK);
		
	}
	
	@Operation(summary = "Ricerca uno o più articoli per descrizione o parte", description = "Restituisce i dati dell'articolo in formato JSON", tags = { "ArticoliDto" })
	  @ApiResponses(value = {
	      @ApiResponse(responseCode = "200", description = "L'articolo/i cercato/i sono stati trovati!", content = @Content(schema = @Schema(implementation = ArticoliDto.class))),
	      @ApiResponse(responseCode = "401", description = "Utente non AUTENTICATO", content = @Content),
	      @ApiResponse(responseCode = "403", description = "Utente Non AUTORIZZATO ad accedere alle informazioni", content = @Content),
	      @ApiResponse(responseCode = "404", description = "L'articolo/i cercato/i NON sono stati trovati!", content = @Content) }) 
	@GetMapping(value = "/cerca/descrizione/{filter}", produces = "application/json")
	@SneakyThrows
	public ResponseEntity<List<ArticoliDto>> listArtByDesc(@Parameter(
            description = "Filter per ricerca articolo (ex: catégorie, nom, ou ID)",
            required = true,
            example = "electronique"
    )@PathVariable("filter") String Filter)
	{
		log.info("****** Otteniamo gli articoli con Descrizione: " + Filter + " *******");
		
		List<ArticoliDto> articoli = articoliService.SelByDescrizione(Filter);
		
		if (articoli.isEmpty())
		{
			String ErrMsg = String.format("Non e' stato trovato alcun articolo avente descrizione %s", Filter);
			
			log.warning(ErrMsg);
			
			throw new NotFoundException(ErrMsg);
			
		}
		
		return new ResponseEntity<List<ArticoliDto>>(articoli, HttpStatus.OK);
	}
	
	@PostMapping(value = "/inserisci", produces = "application/json")
	@SneakyThrows
	public ResponseEntity<InfoMsg> createArt(@Valid @RequestBody Articoli articolo, BindingResult bindingResult) 
	{
		log.info("Salviamo l'articolo con codice " + articolo.getCodArt());
		
		//controllo validità dati articolo
		if (bindingResult.hasErrors())
		{
			String MsgErr = errMessage.getMessage(bindingResult.getFieldError(), LocaleContextHolder.getLocale());
			
			log.warning(MsgErr);
			
			throw new BindingException(MsgErr);
		}
		
		//Disabilitare se si vuole gestire anche la modifica 
		ArticoliDto checkArt =  articoliService.SelByCodArt(articolo.getCodArt());
		
		if (checkArt != null)
		{
			String MsgErr = String.format("Articolo %s presente in anagrafica! "
					+ "Impossibile utilizzare il metodo POST", articolo.getCodArt());
			
			log.warning(MsgErr);
			
			throw new DuplicateException(MsgErr);
		}
		
		articoliService.InsArticolo(articolo);
		
		return new ResponseEntity<InfoMsg>(new InfoMsg(LocalDate.now(), 
				"Inserimento Articolo Eseguita con successo!"), HttpStatus.CREATED);
	}
	
	@SneakyThrows
	@RequestMapping(value = "/modifica", method = RequestMethod.PUT)
	public ResponseEntity<InfoMsg> updateArt(@Valid @RequestBody Articoli articolo, BindingResult bindingResult)
	{
		log.info("Modifichiamo l'articolo con codice " + articolo.getCodArt());
		
		if (bindingResult.hasErrors())
		{
			String MsgErr = errMessage.getMessage(bindingResult.getFieldError(), LocaleContextHolder.getLocale());
			
			log.warning(MsgErr);

			throw new BindingException(MsgErr);
		}
		
		ArticoliDto checkArt =  articoliService.SelByCodArt(articolo.getCodArt());

		if (checkArt == null)
		{
			String MsgErr = String.format("Articolo %s non presente in anagrafica! "
					+ "Impossibile utilizzare il metodo PUT", articolo.getCodArt());
			
			log.warning(MsgErr);
			
			throw new NotFoundException(MsgErr);
		}
		
		articoliService.InsArticolo(articolo);
		
		return new ResponseEntity<InfoMsg>(new InfoMsg(LocalDate.now(), 
				"Modifica Articolo Eseguita con successo!"), HttpStatus.CREATED);
	}
	
	@SneakyThrows
	@DeleteMapping(value = "/elimina/{codart}", produces = "application/json" )
	public ResponseEntity<?> deleteArt(@PathVariable("codart") String CodArt)
	{
		log.info("Eliminiamo l'articolo con codice " + CodArt);
		
		Articoli articolo = articoliService.SelByCodArt2(CodArt);
		
		if (articolo == null)
		{
			String MsgErr = String.format("Articolo %s non presente in anagrafica!",CodArt);
			
			log.warning(MsgErr);
			
			throw new NotFoundException(MsgErr);
		}
		
		articoliService.DelArticolo(articolo);
		
		ObjectMapper mapper = new ObjectMapper();
		ObjectNode responseNode = mapper.createObjectNode();
		
		responseNode.put("code", HttpStatus.OK.toString());
		responseNode.put("message", "Eliminazione Articolo " + CodArt + " Eseguita Con Successo");
		
		return new ResponseEntity<>(responseNode, new HttpHeaders(), HttpStatus.OK);
				
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
}
