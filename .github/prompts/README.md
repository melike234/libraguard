# Test prompt'ları

Her klasör bir test sınıfına, her dosya o sınıftaki bir test case'ine karşılık gelir (**22 test sınıfı, 107 prompt**).

## Agent modunda kullanım

1. IDE/Copilot Chat'i **Agent** modunda aç.
2. İlgili `.prompt.md` dosyasını sohbete ekle ve "Bu prompt'u uygula" yaz.
3. Üretilen değişikliği incele, ardından `mvn test` ile tüm testleri çalıştır (E2E için `mvn test -Dgroups=e2e -Dsurefire.excludedGroups=skip-none`).

Dosya adı biçimi: `<NestedSınıf>_<testMetodu>.prompt.md`. Nested sınıfı olmayan testlerde yalnızca metot adı vardır.

Bir testin beklenen davranışı değişirse önce prompt'u, sonra testi güncelle.

## AiFunctionalAgentTest (3)

AI Fonksiyonel Ajanı OpenAPI ve sınır/negatif API testleri

| Prompt | Doğruladığı davranış |
|---|---|
| [openApiDocsExposeCoreEndpoints](AiFunctionalAgentTest/openApiDocsExposeCoreEndpoints.prompt.md) | `openApiDocsExposeCoreEndpoints` davranışını doğrula (open Api Docs Expose Core Endpoints). |
| [negativeAndBoundaryBookInputsReturn400](AiFunctionalAgentTest/negativeAndBoundaryBookInputsReturn400.prompt.md) | `negativeAndBoundaryBookInputsReturn400` davranışını doğrula (negative And Boundary Book Inputs Return400). |
| [nonExistentEntitiesAndInvalidMemberEmailReturnExpectedErrors](AiFunctionalAgentTest/nonExistentEntitiesAndInvalidMemberEmailReturnExpectedErrors.prompt.md) | `nonExistentEntitiesAndInvalidMemberEmailReturnExpectedErrors` davranışını doğrula (non Existent Entities And Invalid Member Email Return Expected Errors). |

## AiGeneratedGapTest (2)

AI Agent tarafından JaCoCo gap analiziyle üretilen testler

| Prompt | Doğruladığı davranış |
|---|---|
| [policyFineBoundaryAroundDayFourteenAndThirty](AiGeneratedGapTest/policyFineBoundaryAroundDayFourteenAndThirty.prompt.md) | `policyFineBoundaryAroundDayFourteenAndThirty` davranışını doğrula (policy Fine Boundary Around Day Fourteen And Thirty). |
| [policyOverdueBoundaryHandlesBeforeOnAndAfterDueDate](AiGeneratedGapTest/policyOverdueBoundaryHandlesBeforeOnAndAfterDueDate.prompt.md) | `policyOverdueBoundaryHandlesBeforeOnAndAfterDueDate` davranışını doğrula (policy Overdue Boundary Handles Before On And After Due Date). |

## AiPerformanceAgentTest (2)

AI Performans & Eşzamanlılık Ajanı (SLA ve 409 Conflict) testleri

| Prompt | Doğruladığı davranış |
|---|---|
| [burstBookListRequestsStayWithinLatencySla](AiPerformanceAgentTest/burstBookListRequestsStayWithinLatencySla.prompt.md) | `burstBookListRequestsStayWithinLatencySla` davranışını doğrula (burst Book List Requests Stay Within Latency Sla). |
| [duplicateIsbnReturns409ConflictInsteadOf500](AiPerformanceAgentTest/duplicateIsbnReturns409ConflictInsteadOf500.prompt.md) | `duplicateIsbnReturns409ConflictInsteadOf500` davranışını doğrula (duplicate Isbn Returns409 Conflict Instead Of500). |

## AiSecurityAgentTest (3)

AI Güvenlik Ajanı (401/403, SQLi, veri sızıntısı) testleri

| Prompt | Doğruladığı davranış |
|---|---|
| [unauthenticatedApiRequestIsRejectedWith401](AiSecurityAgentTest/unauthenticatedApiRequestIsRejectedWith401.prompt.md) | `unauthenticatedApiRequestIsRejectedWith401` davranışını doğrula (unauthenticated Api Request Is Rejected With401). |
| [memberCannotEscalateToAdminUsersEndpoint](AiSecurityAgentTest/memberCannotEscalateToAdminUsersEndpoint.prompt.md) | `memberCannotEscalateToAdminUsersEndpoint` davranışını doğrula (member Cannot Escalate To Admin Users Endpoint). |
| [sqlInjectionQueryDoesNotCauseServerErrorAndPasswordHashNeverLeaks](AiSecurityAgentTest/sqlInjectionQueryDoesNotCauseServerErrorAndPasswordHashNeverLeaks.prompt.md) | `sqlInjectionQueryDoesNotCauseServerErrorAndPasswordHashNeverLeaks` davranışını doğrula (sql Injection Query Does Not Cause Server Error And Password Hash Never Leaks). |

## AuthAndRbacControllerTest (6)

3 rollü kimlik doğrulama ve RBAC (401/403) API testleri

| Prompt | Doğruladığı davranış |
|---|---|
| [unauthenticatedApiRequestsReturn401Json](AuthAndRbacControllerTest/unauthenticatedApiRequestsReturn401Json.prompt.md) | `unauthenticatedApiRequestsReturn401Json` davranışını doğrula (unauthenticated Api Requests Return401 Json). |
| [registerCreatesMemberWithoutLeakingPasswordAndRejectsDuplicate](AuthAndRbacControllerTest/registerCreatesMemberWithoutLeakingPasswordAndRejectsDuplicate.prompt.md) | `registerCreatesMemberWithoutLeakingPasswordAndRejectsDuplicate` davranışını doğrula (register Creates Member Without Leaking Password And Rejects Duplicate). |
| [loginRejectsWrongPasswordWith401AndAcceptsValidCredentials](AuthAndRbacControllerTest/loginRejectsWrongPasswordWith401AndAcceptsValidCredentials.prompt.md) | `loginRejectsWrongPasswordWith401AndAcceptsValidCredentials` davranışını doğrula (login Rejects Wrong Password With401 And Accepts Valid Credentials). |
| [memberCanReadBooksButGets403OnWriteMembersLoansAndAdmin](AuthAndRbacControllerTest/memberCanReadBooksButGets403OnWriteMembersLoansAndAdmin.prompt.md) | `memberCanReadBooksButGets403OnWriteMembersLoansAndAdmin` davranışını doğrula (member Can Read Books But Gets403 On Write Members Loans And Admin). |
| [librarianCanManageBooksMembersAndLoansButGets403OnAdminEndpoints](AuthAndRbacControllerTest/librarianCanManageBooksMembersAndLoansButGets403OnAdminEndpoints.prompt.md) | `librarianCanManageBooksMembersAndLoansButGets403OnAdminEndpoints` davranışını doğrula (librarian Can Manage Books Members And Loans But Gets403 On Admin Endpoints). |
| [adminCanListUsersAndChangeRoleToLibrarian](AuthAndRbacControllerTest/adminCanListUsersAndChangeRoleToLibrarian.prompt.md) | `adminCanListUsersAndChangeRoleToLibrarian` davranışını doğrula (admin Can List Users And Change Role To Librarian). |

## BookControllerTest (3)

`/api/books` REST API ve OpenAPI testleri

| Prompt | Doğruladığı davranış |
|---|---|
| [createListFilterUpdateAndDeleteBook](BookControllerTest/createListFilterUpdateAndDeleteBook.prompt.md) | `createListFilterUpdateAndDeleteBook` davranışını doğrula (create List Filter Update And Delete Book). |
| [returnsConflictOnDuplicateIsbnAndBadRequestOnInvalidPayload](BookControllerTest/returnsConflictOnDuplicateIsbnAndBadRequestOnInvalidPayload.prompt.md) | `returnsConflictOnDuplicateIsbnAndBadRequestOnInvalidPayload` davranışını doğrula (returns Conflict On Duplicate Isbn And Bad Request On Invalid Payload). |
| [openApiDocsEndpointIsAccessible](BookControllerTest/openApiDocsEndpointIsAccessible.prompt.md) | `openApiDocsEndpointIsAccessible` davranışını doğrula (open Api Docs Endpoint Is Accessible). |

## ExtendedWebControllerTest (13)

18 ekranlık genişletilmiş Thymeleaf web arayüzü testleri

| Prompt | Doğruladığı davranış |
|---|---|
| [registerPageIsPublicAndCreatesNewMember](ExtendedWebControllerTest/registerPageIsPublicAndCreatesNewMember.prompt.md) | `registerPageIsPublicAndCreatesNewMember` davranışını doğrula (register Page Is Public And Creates New Member). |
| [adminCanViewBookDetailNewAndEditForms](ExtendedWebControllerTest/adminCanViewBookDetailNewAndEditForms.prompt.md) | `adminCanViewBookDetailNewAndEditForms` davranışını doğrula (admin Can View Book Detail New And Edit Forms). |
| [adminCanViewMemberDetailAndOverdueLoans](ExtendedWebControllerTest/adminCanViewMemberDetailAndOverdueLoans.prompt.md) | `adminCanViewMemberDetailAndOverdueLoans` davranışını doğrula (admin Can View Member Detail And Overdue Loans). |
| [adminCanViewUsersAndReportsAndChangeRole](ExtendedWebControllerTest/adminCanViewUsersAndReportsAndChangeRole.prompt.md) | `adminCanViewUsersAndReportsAndChangeRole` davranışını doğrula (admin Can View Users And Reports And Change Role). |
| [librarianGetsForbiddenOnAdminWebPages](ExtendedWebControllerTest/librarianGetsForbiddenOnAdminWebPages.prompt.md) | `librarianGetsForbiddenOnAdminWebPages` davranışını doğrula (librarian Gets Forbidden On Admin Web Pages). |
| [memberCanViewOwnLoansAndProfileAndAccessDeniedPage](ExtendedWebControllerTest/memberCanViewOwnLoansAndProfileAndAccessDeniedPage.prompt.md) | `memberCanViewOwnLoansAndProfileAndAccessDeniedPage` davranışını doğrula (member Can View Own Loans And Profile And Access Denied Page). |
| [memberCanChangeOwnPassword](ExtendedWebControllerTest/memberCanChangeOwnPassword.prompt.md) | `memberCanChangeOwnPassword` davranışını doğrula (member Can Change Own Password). |
| [memberCanSubmitAndViewFeedback](ExtendedWebControllerTest/memberCanSubmitAndViewFeedback.prompt.md) | `memberCanSubmitAndViewFeedback` davranışını doğrula (member Can Submit And View Feedback). |
| [adminCanViewAndRespondToFeedbackAndActivatePassiveMember](ExtendedWebControllerTest/adminCanViewAndRespondToFeedbackAndActivatePassiveMember.prompt.md) | `adminCanViewAndRespondToFeedbackAndActivatePassiveMember` davranışını doğrula (admin Can View And Respond To Feedback And Activate Passive Member). |
| [adminCanRestockBookAndCannotDemoteOwnRole](ExtendedWebControllerTest/adminCanRestockBookAndCannotDemoteOwnRole.prompt.md) | `adminCanRestockBookAndCannotDemoteOwnRole` davranışını doğrula (admin Can Restock Book And Cannot Demote Own Role). |
| [memberCanRequestActivationAndReserveAndCancelDepletedBook](ExtendedWebControllerTest/memberCanRequestActivationAndReserveAndCancelDepletedBook.prompt.md) | `memberCanRequestActivationAndReserveAndCancelDepletedBook` davranışını doğrula (member Can Request Activation And Reserve And Cancel Depleted Book). |
| [memberSelfBorrowRedirectsToBooks](ExtendedWebControllerTest/memberSelfBorrowRedirectsToBooks.prompt.md) | `memberSelfBorrowRedirectsToBooks` davranışını doğrula (member Self Borrow Redirects To Books). |
| [adminCanViewAuditLogsPage](ExtendedWebControllerTest/adminCanViewAuditLogsPage.prompt.md) | `adminCanViewAuditLogsPage` davranışını doğrula (admin Can View Audit Logs Page). |

## LoanControllerTest (2)

`/api/loans` ödünç/iade REST API testleri

| Prompt | Doğruladığı davranış |
|---|---|
| [borrowAndReturnFlowUpdatesStockAndCalculatesFine](LoanControllerTest/borrowAndReturnFlowUpdatesStockAndCalculatesFine.prompt.md) | `borrowAndReturnFlowUpdatesStockAndCalculatesFine` davranışını doğrula (borrow And Return Flow Updates Stock And Calculates Fine). |
| [returnsNotFoundForMissingLoanAndBadRequestForZeroStockOrInactiveMember](LoanControllerTest/returnsNotFoundForMissingLoanAndBadRequestForZeroStockOrInactiveMember.prompt.md) | `returnsNotFoundForMissingLoanAndBadRequestForZeroStockOrInactiveMember` davranışını doğrula (returns Not Found For Missing Loan And Bad Request For Zero Stock Or Inactive Member). |

## MemberControllerTest (2)

`/api/members` REST API testleri

| Prompt | Doğruladığı davranış |
|---|---|
| [createListToggleStatusUpdateAndDeleteMember](MemberControllerTest/createListToggleStatusUpdateAndDeleteMember.prompt.md) | `createListToggleStatusUpdateAndDeleteMember` davranışını doğrula (create List Toggle Status Update And Delete Member). |
| [returnsConflictOnDuplicateEmailAndBadRequestOnInvalidPayload](MemberControllerTest/returnsConflictOnDuplicateEmailAndBadRequestOnInvalidPayload.prompt.md) | `returnsConflictOnDuplicateEmailAndBadRequestOnInvalidPayload` davranışını doğrula (returns Conflict On Duplicate Email And Bad Request On Invalid Payload). |

## WebControllerTest (4)

Temel Thymeleaf web sayfaları ve oturum testleri

| Prompt | Doğruladığı davranış |
|---|---|
| [unauthenticatedRequestsRedirectToLogin](WebControllerTest/unauthenticatedRequestsRedirectToLogin.prompt.md) | `unauthenticatedRequestsRedirectToLogin` davranışını doğrula (unauthenticated Requests Redirect To Login). |
| [invalidLoginRedirectsBackToLoginWithError](WebControllerTest/invalidLoginRedirectsBackToLoginWithError.prompt.md) | `invalidLoginRedirectsBackToLoginWithError` davranışını doğrula (invalid Login Redirects Back To Login With Error). |
| [authenticatedAdminCanRenderMainPages](WebControllerTest/authenticatedAdminCanRenderMainPages.prompt.md) | `authenticatedAdminCanRenderMainPages` davranışını doğrula (authenticated Admin Can Render Main Pages). |
| [memberGetsForbiddenOnMembersAndLoansWebPages](WebControllerTest/memberGetsForbiddenOnMembersAndLoansWebPages.prompt.md) | `memberGetsForbiddenOnMembersAndLoansWebPages` davranışını doğrula (member Gets Forbidden On Members And Loans Web Pages). |

## LibraGuardE2ETest (9)

Selenium Headless Chrome E2E testleri (`@Tag("e2e")`)

| Prompt | Doğruladığı davranış |
|---|---|
| [loginRejectsInvalidCredentialsAndAcceptsValidAdminLogin](LibraGuardE2ETest/loginRejectsInvalidCredentialsAndAcceptsValidAdminLogin.prompt.md) | `loginRejectsInvalidCredentialsAndAcceptsValidAdminLogin` davranışını doğrula (login Rejects Invalid Credentials And Accepts Valid Admin Login). |
| [userCanRegisterAndSignInAsMember](LibraGuardE2ETest/userCanRegisterAndSignInAsMember.prompt.md) | `userCanRegisterAndSignInAsMember` davranışını doğrula (user Can Register And Sign In As Member). |
| [memberRoleCanViewBooksAndMyLoansButGets403OnAdminAndMembers](LibraGuardE2ETest/memberRoleCanViewBooksAndMyLoansButGets403OnAdminAndMembers.prompt.md) | `memberRoleCanViewBooksAndMyLoansButGets403OnAdminAndMembers` davranışını doğrula (member Role Can View Books And My Loans But Gets403 On Admin And Members). |
| [librarianCanOpenOperationsButGets403OnAdminPages](LibraGuardE2ETest/librarianCanOpenOperationsButGets403OnAdminPages.prompt.md) | `librarianCanOpenOperationsButGets403OnAdminPages` davranışını doğrula (librarian Can Open Operations But Gets403 On Admin Pages). |
| [adminCanViewUsersAndReportsAndProfilePages](LibraGuardE2ETest/adminCanViewUsersAndReportsAndProfilePages.prompt.md) | `adminCanViewUsersAndReportsAndProfilePages` davranışını doğrula (admin Can View Users And Reports And Profile Pages). |
| [userCanAddBookMemberBorrowAndReturnThroughBrowser](LibraGuardE2ETest/userCanAddBookMemberBorrowAndReturnThroughBrowser.prompt.md) | `userCanAddBookMemberBorrowAndReturnThroughBrowser` davranışını doğrula (user Can Add Book Member Borrow And Return Through Browser). |
| [logoutRedirectsToLoginPage](LibraGuardE2ETest/logoutRedirectsToLoginPage.prompt.md) | `logoutRedirectsToLoginPage` davranışını doğrula (logout Redirects To Login Page). |
| [memberFeedbackCanBeSubmittedAndAnsweredByAdminInBrowser](LibraGuardE2ETest/memberFeedbackCanBeSubmittedAndAnsweredByAdminInBrowser.prompt.md) | `memberFeedbackCanBeSubmittedAndAnsweredByAdminInBrowser` davranışını doğrula (member Feedback Can Be Submitted And Answered By Admin In Browser). |
| [sidebarCollapseBackButtonAndBooksViewToggleWorkActively](LibraGuardE2ETest/sidebarCollapseBackButtonAndBooksViewToggleWorkActively.prompt.md) | `sidebarCollapseBackButtonAndBooksViewToggleWorkActively` davranışını doğrula (sidebar Collapse Back Button And Books View Toggle Work Actively). |

## LibraryFlowIntegrationTest (3)

Uçtan uca Controller–Service–Repository–DB entegrasyon testleri

| Prompt | Doğruladığı davranış |
|---|---|
| [enforcesThreeActiveLoanLimitAndBlocksDeleteWhileBorrowed](LibraryFlowIntegrationTest/enforcesThreeActiveLoanLimitAndBlocksDeleteWhileBorrowed.prompt.md) | `enforcesThreeActiveLoanLimitAndBlocksDeleteWhileBorrowed` davranışını doğrula (enforces Three Active Loan Limit And Blocks Delete While Borrowed). |
| [blocksBorrowWhenMemberHasOverdueBookAndCapsFineAt150Tl](LibraryFlowIntegrationTest/blocksBorrowWhenMemberHasOverdueBookAndCapsFineAt150Tl.prompt.md) | `blocksBorrowWhenMemberHasOverdueBookAndCapsFineAt150Tl` davranışını doğrula (blocks Borrow When Member Has Overdue Book And Caps Fine At150 Tl). |
| [actuatorHealthReportsUp](LibraryFlowIntegrationTest/actuatorHealthReportsUp.prompt.md) | `actuatorHealthReportsUp` davranışını doğrula (actuator Health Reports Up). |

## LibraGuardApplicationTests (1)

Spring context açılışı

| Prompt | Doğruladığı davranış |
|---|---|
| [contextLoads](LibraGuardApplicationTests/contextLoads.prompt.md) | `contextLoads` davranışını doğrula (context Loads). |

## AdminAnalyticsServiceTest (2)

Yönetici stok artırım uyarıları ve kategori analitik birim testleri

| Prompt | Doğruladığı davranış |
|---|---|
| [getStockAlerts_returnsDepletedBooksSortedByWaitingDemand](AdminAnalyticsServiceTest/getStockAlerts_returnsDepletedBooksSortedByWaitingDemand.prompt.md) | `getStockAlerts_returnsDepletedBooksSortedByWaitingDemand` davranışını doğrula (get Stock Alerts returns Depleted Books Sorted By Waiting Demand). |
| [getCategoryDistribution_groupsAndSortsDescending](AdminAnalyticsServiceTest/getCategoryDistribution_groupsAndSortsDescending.prompt.md) | `getCategoryDistribution_groupsAndSortsDescending` davranışını doğrula (get Category Distribution groups And Sorts Descending). |

## AuditLogServiceTest (2)

Yönetici işlem geçmişi (Audit Log) birim testleri

| Prompt | Doğruladığı davranış |
|---|---|
| [record_savesSanitizedAuditLog](AuditLogServiceTest/record_savesSanitizedAuditLog.prompt.md) | `record_savesSanitizedAuditLog` davranışını doğrula (record saves Sanitized Audit Log). |
| [listRecent_usesFilterWhenProvidedOrTop100Otherwise](AuditLogServiceTest/listRecent_usesFilterWhenProvidedOrTop100Otherwise.prompt.md) | `listRecent_usesFilterWhenProvidedOrTop100Otherwise` davranışını doğrula (list Recent uses Filter When Provided Or Top100 Otherwise). |

## AuthServiceTest (6)

Kimlik doğrulama ve rol yönetimi birim testleri

| Prompt | Doğruladığı davranış |
|---|---|
| [register_createsMemberRoleWithEncodedPassword](AuthServiceTest/register_createsMemberRoleWithEncodedPassword.prompt.md) | `register_createsMemberRoleWithEncodedPassword` davranışını doğrula (register creates Member Role With Encoded Password). |
| [register_rejectsDuplicateUsername](AuthServiceTest/register_rejectsDuplicateUsername.prompt.md) | `register_rejectsDuplicateUsername` davranışını doğrula (register rejects Duplicate Username). |
| [register_rejectsDuplicateEmail](AuthServiceTest/register_rejectsDuplicateEmail.prompt.md) | `register_rejectsDuplicateEmail` davranışını doğrula (register rejects Duplicate Email). |
| [changeRole_updatesUserRole](AuthServiceTest/changeRole_updatesUserRole.prompt.md) | `changeRole_updatesUserRole` davranışını doğrula (change Role updates User Role). |
| [changeRole_throwsWhenUserMissing](AuthServiceTest/changeRole_throwsWhenUserMissing.prompt.md) | `changeRole_throwsWhenUserMissing` davranışını doğrula (change Role throws When User Missing). |
| [changePassword_rejectsWrongCurrentPassword](AuthServiceTest/changePassword_rejectsWrongCurrentPassword.prompt.md) | `changePassword_rejectsWrongCurrentPassword` davranışını doğrula (change Password rejects Wrong Current Password). |

## BookServiceTest (10)

Kitap iş kuralları birim testleri

| Prompt | Doğruladığı davranış |
|---|---|
| [createBook_normalizesHyphenatedIsbn13AndDefaultsAvailableCopies](BookServiceTest/createBook_normalizesHyphenatedIsbn13AndDefaultsAvailableCopies.prompt.md) | `createBook_normalizesHyphenatedIsbn13AndDefaultsAvailableCopies` davranışını doğrula (create Book normalizes Hyphenated Isbn13 And Defaults Available Copies). |
| [createBook_acceptsTenDigitIsbn](BookServiceTest/createBook_acceptsTenDigitIsbn.prompt.md) | `createBook_acceptsTenDigitIsbn` davranışını doğrula (create Book accepts Ten Digit Isbn). |
| [createBook_rejectsInvalidIsbnLengthOrLetters](BookServiceTest/createBook_rejectsInvalidIsbnLengthOrLetters.prompt.md) | `createBook_rejectsInvalidIsbnLengthOrLetters` davranışını doğrula (create Book rejects Invalid Isbn Length Or Letters). |
| [createBook_rejectsDuplicateIsbn](BookServiceTest/createBook_rejectsDuplicateIsbn.prompt.md) | `createBook_rejectsDuplicateIsbn` davranışını doğrula (create Book rejects Duplicate Isbn). |
| [createBook_rejectsDuplicateTitle](BookServiceTest/createBook_rejectsDuplicateTitle.prompt.md) | `createBook_rejectsDuplicateTitle` davranışını doğrula (create Book rejects Duplicate Title). |
| [createBook_rejectsAvailableGreaterThanTotal](BookServiceTest/createBook_rejectsAvailableGreaterThanTotal.prompt.md) | `createBook_rejectsAvailableGreaterThanTotal` davranışını doğrula (create Book rejects Available Greater Than Total). |
| [getBookById_throwsWhenNotFound](BookServiceTest/getBookById_throwsWhenNotFound.prompt.md) | `getBookById_throwsWhenNotFound` davranışını doğrula (get Book By Id throws When Not Found). |
| [updateBook_rejectsTotalBelowBorrowedCount](BookServiceTest/updateBook_rejectsTotalBelowBorrowedCount.prompt.md) | `updateBook_rejectsTotalBelowBorrowedCount` davranışını doğrula (update Book rejects Total Below Borrowed Count). |
| [deleteBook_rejectsWhenCopiesAreBorrowed](BookServiceTest/deleteBook_rejectsWhenCopiesAreBorrowed.prompt.md) | `deleteBook_rejectsWhenCopiesAreBorrowed` davranışını doğrula (delete Book rejects When Copies Are Borrowed). |
| [deleteBook_deletesWhenAllCopiesAvailable](BookServiceTest/deleteBook_deletesWhenAllCopiesAvailable.prompt.md) | `deleteBook_deletesWhenAllCopiesAvailable` davranışını doğrula (delete Book deletes When All Copies Available). |

## FeedbackServiceTest (5)

Üye şikayet/öneri ve yönetici analiz birim testleri

| Prompt | Doğruladığı davranış |
|---|---|
| [create_savesComplaintWithTrimmedFields](FeedbackServiceTest/create_savesComplaintWithTrimmedFields.prompt.md) | `create_savesComplaintWithTrimmedFields` davranışını doğrula (create saves Complaint With Trimmed Fields). |
| [create_rejectsBlankSubjectOrMessage](FeedbackServiceTest/create_rejectsBlankSubjectOrMessage.prompt.md) | `create_rejectsBlankSubjectOrMessage` davranışını doğrula (create rejects Blank Subject Or Message). |
| [respond_updatesStatusAndAdminReply](FeedbackServiceTest/respond_updatesStatusAndAdminReply.prompt.md) | `respond_updatesStatusAndAdminReply` davranışını doğrula (respond updates Status And Admin Reply). |
| [respond_throwsWhenNotFound](FeedbackServiceTest/respond_throwsWhenNotFound.prompt.md) | `respond_throwsWhenNotFound` davranışını doğrula (respond throws When Not Found). |
| [buildAnalytics_calculatesCountsResolutionRateAndTopTopic](FeedbackServiceTest/buildAnalytics_calculatesCountsResolutionRateAndTopTopic.prompt.md) | `buildAnalytics_calculatesCountsResolutionRateAndTopTopic` davranışını doğrula (build Analytics calculates Counts Resolution Rate And Top Topic). |

## LibraryPolicyTest (5)

Kütüphane ceza ve süre sınır değer testleri

| Prompt | Doğruladığı davranış |
|---|---|
| [calculateDueDate_addsFourteenDays](LibraryPolicyTest/calculateDueDate_addsFourteenDays.prompt.md) | `calculateDueDate_addsFourteenDays` davranışını doğrula (calculate Due Date adds Fourteen Days). |
| [calculateFine_returnsZeroWithinFourteenDays](LibraryPolicyTest/calculateFine_returnsZeroWithinFourteenDays.prompt.md) | `calculateFine_returnsZeroWithinFourteenDays` davranışını doğrula (calculate Fine returns Zero Within Fourteen Days). |
| [calculateFine_chargesFiveTlPerLateDay](LibraryPolicyTest/calculateFine_chargesFiveTlPerLateDay.prompt.md) | `calculateFine_chargesFiveTlPerLateDay` davranışını doğrula (calculate Fine charges Five Tl Per Late Day). |
| [calculateFine_capsAtOneHundredFiftyTl](LibraryPolicyTest/calculateFine_capsAtOneHundredFiftyTl.prompt.md) | `calculateFine_capsAtOneHundredFiftyTl` davranışını doğrula (calculate Fine caps At One Hundred Fifty Tl). |
| [isOverdue_returnsTrueOnlyAfterDueDate](LibraryPolicyTest/isOverdue_returnsTrueOnlyAfterDueDate.prompt.md) | `isOverdue_returnsTrueOnlyAfterDueDate` davranışını doğrula (is Overdue returns True Only After Due Date). |

## LoanServiceTest (9)

Ödünç & iade iş kuralları birim testleri

| Prompt | Doğruladığı davranış |
|---|---|
| [borrowBook_decrementsStockAndSetsFourteenDayDueDate](LoanServiceTest/borrowBook_decrementsStockAndSetsFourteenDayDueDate.prompt.md) | `borrowBook_decrementsStockAndSetsFourteenDayDueDate` davranışını doğrula (borrow Book decrements Stock And Sets Fourteen Day Due Date). |
| [borrowBook_rejectsInactiveMember](LoanServiceTest/borrowBook_rejectsInactiveMember.prompt.md) | `borrowBook_rejectsInactiveMember` davranışını doğrula (borrow Book rejects Inactive Member). |
| [borrowBook_rejectsMemberWithOverdueLoan](LoanServiceTest/borrowBook_rejectsMemberWithOverdueLoan.prompt.md) | `borrowBook_rejectsMemberWithOverdueLoan` davranışını doğrula (borrow Book rejects Member With Overdue Loan). |
| [borrowBook_rejectsWhenMemberAlreadyHasThreeActiveLoans](LoanServiceTest/borrowBook_rejectsWhenMemberAlreadyHasThreeActiveLoans.prompt.md) | `borrowBook_rejectsWhenMemberAlreadyHasThreeActiveLoans` davranışını doğrula (borrow Book rejects When Member Already Has Three Active Loans). |
| [borrowBook_rejectsSameBookAlreadyActiveForMember](LoanServiceTest/borrowBook_rejectsSameBookAlreadyActiveForMember.prompt.md) | `borrowBook_rejectsSameBookAlreadyActiveForMember` davranışını doğrula (borrow Book rejects Same Book Already Active For Member). |
| [borrowBook_rejectsWhenStockIsZero](LoanServiceTest/borrowBook_rejectsWhenStockIsZero.prompt.md) | `borrowBook_rejectsWhenStockIsZero` davranışını doğrula (borrow Book rejects When Stock Is Zero). |
| [returnBook_restoresStockAndCalculatesLateFine](LoanServiceTest/returnBook_restoresStockAndCalculatesLateFine.prompt.md) | `returnBook_restoresStockAndCalculatesLateFine` davranışını doğrula (return Book restores Stock And Calculates Late Fine). |
| [returnBook_rejectsAlreadyReturnedLoan](LoanServiceTest/returnBook_rejectsAlreadyReturnedLoan.prompt.md) | `returnBook_rejectsAlreadyReturnedLoan` davranışını doğrula (return Book rejects Already Returned Loan). |
| [getLoanById_throwsWhenNotFound](LoanServiceTest/getLoanById_throwsWhenNotFound.prompt.md) | `getLoanById_throwsWhenNotFound` davranışını doğrula (get Loan By Id throws When Not Found). |

## MemberServiceTest (9)

Üye iş kuralları birim testleri

| Prompt | Doğruladığı davranış |
|---|---|
| [createMember_normalizesEmailAndDefaultsActiveToTrue](MemberServiceTest/createMember_normalizesEmailAndDefaultsActiveToTrue.prompt.md) | `createMember_normalizesEmailAndDefaultsActiveToTrue` davranışını doğrula (create Member normalizes Email And Defaults Active To True). |
| [createMember_respectsExplicitInactiveFlag](MemberServiceTest/createMember_respectsExplicitInactiveFlag.prompt.md) | `createMember_respectsExplicitInactiveFlag` davranışını doğrula (create Member respects Explicit Inactive Flag). |
| [createMember_rejectsDuplicateEmail](MemberServiceTest/createMember_rejectsDuplicateEmail.prompt.md) | `createMember_rejectsDuplicateEmail` davranışını doğrula (create Member rejects Duplicate Email). |
| [createMember_rejectsDuplicateFullName](MemberServiceTest/createMember_rejectsDuplicateFullName.prompt.md) | `createMember_rejectsDuplicateFullName` davranışını doğrula (create Member rejects Duplicate Full Name). |
| [getMemberById_throwsWhenNotFound](MemberServiceTest/getMemberById_throwsWhenNotFound.prompt.md) | `getMemberById_throwsWhenNotFound` davranışını doğrula (get Member By Id throws When Not Found). |
| [updateMember_updatesFieldsAndPreservesStatusWhenActiveIsNull](MemberServiceTest/updateMember_updatesFieldsAndPreservesStatusWhenActiveIsNull.prompt.md) | `updateMember_updatesFieldsAndPreservesStatusWhenActiveIsNull` davranışını doğrula (update Member updates Fields And Preserves Status When Active Is Null). |
| [updateMember_rejectsEmailUsedByAnotherMember](MemberServiceTest/updateMember_rejectsEmailUsedByAnotherMember.prompt.md) | `updateMember_rejectsEmailUsedByAnotherMember` davranışını doğrula (update Member rejects Email Used By Another Member). |
| [updateMemberStatus_togglesActiveState](MemberServiceTest/updateMemberStatus_togglesActiveState.prompt.md) | `updateMemberStatus_togglesActiveState` davranışını doğrula (update Member Status toggles Active State). |
| [deleteMember_deletesExistingRecord](MemberServiceTest/deleteMember_deletesExistingRecord.prompt.md) | `deleteMember_deletesExistingRecord` davranışını doğrula (delete Member deletes Existing Record). |

## ReservationServiceTest (6)

Kitap rezervasyonu ve sıra kuralları birim testleri

| Prompt | Doğruladığı davranış |
|---|---|
| [reserveBook_createsWaitingReservationWhenOutOfStock](ReservationServiceTest/reserveBook_createsWaitingReservationWhenOutOfStock.prompt.md) | `reserveBook_createsWaitingReservationWhenOutOfStock` davranışını doğrula (reserve Book creates Waiting Reservation When Out Of Stock). |
| [reserveBook_allowsReservationWithTargetDateEvenWhenInStock](ReservationServiceTest/reserveBook_allowsReservationWithTargetDateEvenWhenInStock.prompt.md) | `reserveBook_allowsReservationWithTargetDateEvenWhenInStock` davranışını doğrula (reserve Book allows Reservation With Target Date Even When In Stock). |
| [reserveBook_rejectsPastTargetDate](ReservationServiceTest/reserveBook_rejectsPastTargetDate.prompt.md) | `reserveBook_rejectsPastTargetDate` davranışını doğrula (reserve Book rejects Past Target Date). |
| [reserveBook_rejectsWhenAlreadyBorrowedBySameMember](ReservationServiceTest/reserveBook_rejectsWhenAlreadyBorrowedBySameMember.prompt.md) | `reserveBook_rejectsWhenAlreadyBorrowedBySameMember` davranışını doğrula (reserve Book rejects When Already Borrowed By Same Member). |
| [reserveBook_rejectsDuplicateWaitingReservation](ReservationServiceTest/reserveBook_rejectsDuplicateWaitingReservation.prompt.md) | `reserveBook_rejectsDuplicateWaitingReservation` davranışını doğrula (reserve Book rejects Duplicate Waiting Reservation). |
| [cancelReservation_blocksCancellingAnotherMembersReservation](ReservationServiceTest/cancelReservation_blocksCancellingAnotherMembersReservation.prompt.md) | `cancelReservation_blocksCancellingAnotherMembersReservation` davranışını doğrula (cancel Reservation blocks Cancelling Another Members Reservation). |
