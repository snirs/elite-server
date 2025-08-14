package com.spear.avipoker.web.rest;

import com.spear.avipoker.config.ApplicationProperties;
import com.spear.avipoker.domain.ErrorReport;
import com.spear.avipoker.repository.ErrorReportRepository;
import com.spear.avipoker.security.SecurityUtils;
import com.spear.avipoker.service.CasinoManagerService;
import com.spear.avipoker.service.UserActivityService;
import com.spear.avipoker.service.UserTableSessionService;
import com.spear.avipoker.service.dto.*;
import com.spear.avipoker.service.impl.AppModeServiceImpl;
import com.spear.avipoker.service.manager.UserManagerService;
import com.spear.avipoker.service.manager.dto.ManagedUserDTO;
import com.spear.avipoker.web.rest.errors.BadRequestException;
import com.spear.avipoker.web.rest.util.ErrorResponseUtility;
import com.spear.avipoker.web.rest.util.HeaderUtil;
import com.spear.avipoker.web.rest.util.StringResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Created by Ivan on 10/11/19.
 */

@RestController
@RequestMapping("/api")
public class TableGameController {

    private final Logger log = LoggerFactory.getLogger(TableGameController.class);

    private static final String ENTITY_NAME = "TableGameController";

    @Autowired
    private ApplicationProperties applicationProperties;

    @Autowired
    private CasinoManagerService casinoManagerService;

    @Autowired
    private UserTableSessionService userTableSessionService;

    @Autowired
    private UserActivityService userActivityService;


    @Autowired
    private  ErrorReportRepository errorReportRepository;


    @Autowired
    private UserManagerService userManagerService;

    public TableGameController() {

    }


    //da ne bi opteretili server, jednom u npr.20-40 puta radimo ovde report korisniko aktivnosti, zvog logina sa vise uredjaja
    private void randomReportCurrentUserActivity()
    {
        try {
            if (Math.random() < 0.03f) {
                userActivityService.reportActivityForCurrentUser();
            }
        }
        catch (Exception ex){
            log.error("Cannot report random user activity",ex);
        }
    }

    @Secured({"ROLE_USER"})
    @PostMapping("/reserveseat")
    public ResponseEntity<TableGameActionResultDTO> reserveSeat(@RequestBody JoinGameRequestDTO data,HttpServletRequest request) throws Exception  {
        log.debug("rest call to reserve seat, " + data.getTableUuid());
        try {
            return ResponseUtil.wrapOrNotFound(Optional.ofNullable(casinoManagerService.reserveSeat(data)));
        }

        catch (Exception ex) {
            log.error("Error in reserveseat", ex);
            return ErrorResponseUtility.createBadRequest(ex);
            // return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(ENTITY_NAME, "forbiden", ex.getMessage())).body(null);
        }

    }

//    @Secured({"ROLE_USER"})
//    @PostMapping("/jointable")
//    public ResponseEntity<TableGameActionResultDTO> joinTable(@RequestBody JoinTableRequestDTO data,HttpServletRequest request) throws Exception  {
//        log.debug("rest call to join table " + data.getTableUuid() + ", with entry code: " + data.getEntryCode());
//        try {
//            randomReportCurrentUserActivity();
//            return ResponseUtil.wrapOrNotFound(Optional.ofNullable(casinoManagerService.joinTable(data, true)));
//        }
//        catch (Exception ex) {
//            log.error("Error in jointable", ex);
//            return ErrorResponseUtility.createBadRequest(ex);
//            //return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(ENTITY_NAME, "forbiden", ex.getMessage())).body(null);
//        }
//    }

    @Secured({"ROLE_USER"})
    @PostMapping("/jointable")
    public ResponseEntity<TableGameActionResultDTO> joinTable(@RequestBody JoinTableRequestDTO data,HttpServletRequest request) throws Exception  {
       // log.debug("rest call to join table " + data.getTableUuid() + ", with entry code: " + data.getEntryCode());
        try {
            randomReportCurrentUserActivity();
            return ResponseUtil.wrapOrNotFound(Optional.ofNullable(casinoManagerService.joinTable(data, true)));
        }
        catch (Exception ex) {
            log.error("Error in jointable", ex);
            return ErrorResponseUtility.createBadRequest(ex);
            //return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(ENTITY_NAME, "forbiden", ex.getMessage())).body(null);
        }
    }

    @Secured({"ROLE_USER"})
    @PostMapping("/mtc-get-table-state")
    public ResponseEntity<TableGameActionResultDTO> getTableStateForMTC(@RequestBody DefaultUserRequestDTO data,HttpServletRequest request) throws Exception  {
        log.debug("rest call to get table state for mtc controller");
        try {
            //promeni tip poziva u joinTableRequestDTO
            JoinTableRequestDTO joinTableRequestDTO = new JoinTableRequestDTO();
            joinTableRequestDTO.setTableUuid(data.getTableUuid());
            joinTableRequestDTO.setGameUuid(data.getGameUuid());
            return ResponseUtil.wrapOrNotFound(Optional.ofNullable(casinoManagerService.joinTable(joinTableRequestDTO, false)));
        }
        catch (Exception ex) {
            log.error("Error in mtc-get-table-state", ex);
            return ErrorResponseUtility.createBadRequest(ex);
            //return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(ENTITY_NAME, "forbiden", ex.getMessage())).body(null);
        }
    }

    @Secured({"ROLE_USER"})
    @PostMapping("/joingame")
    public ResponseEntity<TableGameActionResultDTO> joinGame(@RequestBody JoinGameRequestDTO data, HttpServletRequest request) throws Exception  {
        log.debug("rest call to join game "  + data.getTableUuid());
        try
        {
            randomReportCurrentUserActivity();
            TableGameActionResultDTO resultDTO = casinoManagerService.joinGame(data);
            return  ResponseUtil.wrapOrNotFound (Optional.ofNullable(resultDTO));
        }
        catch (Exception ex) {
            log.error("Error in joingame", ex);
            return ErrorResponseUtility.createBadRequest(ex);
            //  return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(ENTITY_NAME, "forbiden", ex.getMessage())).body(null);
        }

    }

    @Secured({"ROLE_USER"})
    @PostMapping("/entryCode")
    public ResponseEntity<StringResponse> entryCodeCheck(@RequestBody JoinTableRequestDTO request) throws Exception  {
        log.debug("rest call to join table " + request.getTableUuid() + ", with entry code: " + request.getEntryCode());
        try
        {
            randomReportCurrentUserActivity();
            String result = casinoManagerService.entryCodeCheck(request);
            return  ResponseUtil.wrapOrNotFound (Optional.ofNullable(new StringResponse(result)));
        }
        catch (Exception ex) {
            //log.error("Error in check entry code", ex);
            return ErrorResponseUtility.createBadRequest(ex);
            //  return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(ENTITY_NAME, "forbiden", ex.getMessage())).body(null);
        }

    }

    @Secured({"ROLE_USER"})
    @PostMapping("/get-buy-in-values")
    public ResponseEntity<BuyInValuesDTO> getCasinoTableBuyInValues(@RequestBody DefaultUserRequestDTO data, HttpServletRequest request) throws Exception  {
        log.debug("rest call to buy in values " + data.getGameUuid());
        try {
            return ResponseUtil.wrapOrNotFound (Optional.ofNullable(userTableSessionService.getMinBuyInValueForReturningUser(data.getTableUuid())));
        }
        catch (Exception ex) {
            log.error("Error in getByuInValues ", ex);
            return ErrorResponseUtility.createBadRequest(ex);
            //return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(ENTITY_NAME, "forbiden", ex.getMessage())).body(null);
        }
    }

    @Secured({"ROLE_USER"})
    @PostMapping("/action")
    public ResponseEntity<TableGameActionResultDTO> playerAction(@RequestBody UserActionDTO data, HttpServletRequest request) throws Exception  {
        log.debug("rest call for player action " + data.getCurrentRoundAction() + ",  amount: " + data.getBetAmount());
        try {
            randomReportCurrentUserActivity();
            TableGameActionResultDTO resultDTO = casinoManagerService.playerAction(data);
            return ResponseUtil.wrapOrNotFound (Optional.ofNullable(resultDTO));
        }
        catch (Exception ex) {
            log.error("Error in playerAction", ex);
            return ErrorResponseUtility.createBadRequest(ex);
            //return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(ENTITY_NAME, "forbiden", ex.getMessage())).body(null);
        }
    }

    @Secured({"ROLE_USER"})
    @PostMapping("/discardcard")
    public ResponseEntity<TableGameActionResultDTO> discardCard(@RequestBody CardDiscardedDTO data, HttpServletRequest request) throws Exception {
        try {
            log.debug("rest call for discard card: " + data.getCardId());
            return ResponseUtil.wrapOrNotFound (Optional.ofNullable(casinoManagerService.discardCard(data)));
        }
        catch (Exception ex) {
            log.error("Error in discadring card", ex);
            return ErrorResponseUtility.createBadRequest(ex);
            //return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(ENTITY_NAME, "forbiden", ex.getMessage())).body(null);
        }
    }

    @Secured({"ROLE_USER"})
    @PostMapping("/getmycards")
    public ResponseEntity<TableGameActionResultDTO> getPlayerCards(@RequestBody DefaultUserRequestDTO data, HttpServletRequest request) throws Exception {
       try {
           log.debug("rest call to get player cards " + data.getTableUuid());
            return ResponseUtil.wrapOrNotFound (Optional.ofNullable(casinoManagerService.getPlayerCards(data)));
       }
       catch (Exception ex) {
           log.error("Error in getmycards card", ex);
           return ErrorResponseUtility.createBadRequest(ex);
           //return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(ENTITY_NAME, "forbiden", ex.getMessage())).body(null);
       }
    }

    @Secured({"ROLE_USER"})
    @PostMapping("/leavegame")
    public ResponseEntity<TableGameActionResultDTO> leaveGame(@RequestBody DefaultUserRequestDTO data, HttpServletRequest request) throws Exception  {
        try {
            log.debug("rest call to leave game " + data.getTableUuid());
            TableGameActionResultDTO resultDTO = casinoManagerService.leaveGame(data);
            return ResponseUtil.wrapOrNotFound (Optional.ofNullable(resultDTO));

        }
        catch (Exception ex) {
            log.error("Error in leaveGame", ex);
            return ErrorResponseUtility.createBadRequest(ex);
            //return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(ENTITY_NAME, "forbiden", ex.getMessage())).body(null);
        }
    }

    @Secured({"ROLE_USER"})
    @PostMapping("/leavetable")
    public ResponseEntity<TableGameActionResultDTO> leaveTable(@RequestBody DefaultUserRequestDTO data, HttpServletRequest request) throws Exception  {
        try {
            log.debug("rest call to leave table " + data.getTableUuid());
            return ResponseUtil.wrapOrNotFound(Optional.ofNullable(casinoManagerService.leaveTable(data)));
        }
        catch (Exception ex) {
            log.error("Error in leaveTable ", ex);
            return ErrorResponseUtility.createBadRequest(ex);
            //return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(ENTITY_NAME, "forbiden", ex.getMessage())).body(null);
        }

    }

    @PostMapping("/abcabc-reset-casino-table-abcabc")
    public ResponseEntity<StringResponse> resetGame(@RequestBody DefaultUserRequestDTO data, HttpServletRequest request) throws Exception  {
        return ResponseUtil.wrapOrNotFound (Optional.ofNullable(new StringResponse(casinoManagerService.resetCasinoTable(data))));
    }

    @PostMapping("/all-tables")
    public ResponseEntity< List<CasinoTableDTO>> getAllTables(HttpServletRequest request){
        try {
            return ResponseUtil.wrapOrNotFound (Optional.ofNullable(casinoManagerService.getActiveTables()));
        }
        catch (Exception ex) {
            log.error("Error in getAllTables", ex);
            return ErrorResponseUtility.createBadRequest(ex);
            // return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(ENTITY_NAME, "forbiden", ex.getMessage())).body(null);
        }
    }

//    @PostMapping("/all-players")
//    public ResponseEntity< List<String>> getAllActivePlayers(HttpServletRequest request){
//        return ResponseUtil.wrapOrNotFound (Optional.ofNullable(casinoManagerService.getAllActivePlayersUUID()));
//    }

    @GetMapping("/all-players")
    public ResponseEntity<ActiveUsersDTO> getAllActivePlayers(){
        try {
            ActiveUsersDTO result = casinoManagerService.getActiveUsersCount();
            return ResponseUtil.wrapOrNotFound(Optional.ofNullable(result));
        }
        catch (Exception ex) {
            log.error("Error in getAllActivePlayers ", ex);
            return ErrorResponseUtility.createBadRequest(ex);
            // return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(ENTITY_NAME, "forbiden", ex.getMessage())).body(null);
        }
    }

    StringResponse okResponse  = new StringResponse("ok");
    @PostMapping("/ping")
    public ResponseEntity<StringResponse> ping(@RequestBody DefaultUserRequestDTO data, HttpServletRequest request){

        if (data.getTableUuid()!=null && !data.getTableUuid().equals("")) {
            casinoManagerService.playerPing(data);
        }
        return ResponseEntity.ok(okResponse);

    }

    @Secured({"ROLE_USER"})
    @PostMapping("/doubleallin")
    public ResponseEntity<StringResponse> doubleAllIn(@RequestBody DoubleAllInDTO data, HttpServletRequest request) throws Exception  {
        boolean result = false;
        if (data.getTableUuid()!=null && !data.getTableUuid().equals("")) {
             result = casinoManagerService.doubleAllIn(data);
        }
        return ResponseEntity.ok(new StringResponse(String.valueOf(result)));
    }

    @Secured({"ROLE_USER"})
    @PostMapping("/pay-to-play-next")
    public ResponseEntity<TableGameActionResultDTO> payToPlayNext(@RequestBody DefaultUserRequestDTO data, HttpServletRequest request){
        try
        {
            log.debug("rest call to pay to play next game " + data.getTableUuid());
            TableGameActionResultDTO result = casinoManagerService.payToPlayNext(data);
            return ResponseUtil.wrapOrNotFound (Optional.ofNullable(result));
        }
        catch (Exception ex) {
            log.error("Error in payToPlayNext", ex);
            return ErrorResponseUtility.createBadRequest(ex);
            //return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(ENTITY_NAME, "forbiden", ex.getMessage())).body(null);
        }
    }

    @Secured({"ROLE_USER"})
    @PostMapping("/add-chips-to-table")
    public ResponseEntity<StringResponse> addChipsToTable(@RequestBody BuyInRequestDTO data, HttpServletRequest request) throws Exception {
       try {
           log.debug("rest call add chips to the table " + data.getTableUuid());
           BigDecimal currentAmount = casinoManagerService.addChipsToTable(data);
           StringResponse response = new StringResponse(currentAmount.toString());
           return ResponseEntity.ok(response);
       }

       catch (Exception ex) {
           log.error("Error in addChipsToTable", ex);
           return ErrorResponseUtility.createBadRequest(ex);
           // return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(ENTITY_NAME, "forbiden", ex.getMessage())).body(null);
       }

    }


    @PostMapping("/chat")
    public ResponseEntity<StringResponse> sendMessage(@RequestBody MessageRequestDTO data, HttpServletRequest request) throws Exception  {
        try {


            log.debug("rest call to chat " + data.getMessage());
            casinoManagerService.sendMessage(data);
            return ResponseEntity.ok(okResponse);
        }
        catch (Exception ex) {
            log.error("Error in chat", ex);
            return ErrorResponseUtility.createBadRequest(ex);
            //  return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(ENTITY_NAME, "forbiden", ex.getMessage())).body(null);
        }

    }

    @Secured({"ROLE_USER"})
    @PostMapping("/my-active-tables")
    public ResponseEntity< List<CasinoTableDTO>> getMyActiveTables(HttpServletRequest request){
        try {
            return ResponseUtil.wrapOrNotFound (Optional.ofNullable(casinoManagerService.getMyActiveCasinoTables()));
        }
        catch (Exception ex) {
            log.error("Error in getMyActiveTables", ex);
            return ErrorResponseUtility.createBadRequest(ex);
        }
    }

    @Secured({"ROLE_USER"})
    @PostMapping("/error-report")
    public ResponseEntity< StringResponse> reportAppError(@RequestBody ErrorReportDTO errorReportDTO){
        try {
            log.debug("rest call to save error report, message: " + errorReportDTO.getMessage() + ", stack trace: " + errorReportDTO.getStackTrace()) ;

            ErrorReport errorReport = new ErrorReport();

            errorReport.setMessage(errorReportDTO.getMessage());
            errorReport.setStackTrace(errorReportDTO.getStackTrace());
            errorReport.setDateTime(ZonedDateTime.now());

            String userLogin = SecurityUtils.getCurrentUserLogin();
            errorReport.setUserLogin(userLogin);

            errorReportRepository.save(errorReport);

            return ResponseEntity.ok(okResponse);

        }
        catch (Exception ex) {
            log.error("Error in saving error report", ex);
            return ErrorResponseUtility.createBadRequest(ex);
        }
    }

    @Autowired
    AppModeServiceImpl appModeService;

    @PostMapping("/check-server-status")
    public ResponseEntity< ServerStatusDTO> checkServerStatus( @RequestBody ServerStatusRequestDTO request){
        try {
            log.debug("Request to get server status, version:" + request.getBuildNumber() + ", device id: " + request.getId());
            return ResponseUtil.wrapOrNotFound (Optional.ofNullable(appModeService.getServerStatus(request) ));
        }
        catch (Exception ex) {
            log.error("Error in getMyActiveTables", ex);
            return ErrorResponseUtility.createBadRequest(ex);
        }
    }

    @PostMapping("/create-user")
    public ResponseEntity<ManagedUserDTO> createAppleUser(@RequestBody UserCreateRequestDTO requestDTO) throws Exception  {
        try {
            log.debug("manager request to create Apple user with login: " + requestDTO.getLogin() + " and password: " + requestDTO.getPassword());

            ManagedUserDTO result = userManagerService.createUserForApple(requestDTO);
            return ResponseUtil.wrapOrNotFound (Optional.ofNullable(result));
        }
        catch (Exception ex) {
            return ErrorResponseUtility.createBadRequest(ex);
        }
    }



//    protected void logAdvanced(String tableUuid, String message){
//
//        log.debug("table Uuid:" + tableUuid + "message: " + message);
//    }
}
