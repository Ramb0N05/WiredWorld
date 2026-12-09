# TRACEABILITY (REQ-ID, Typ, Test, Umgebung)

Umgebung: CI = GitHub Actions ohne Docker; SR = Server Runner mit echter Engine; manuell = manuelle Pruefschritte.

| REQ-ID | Typ | Test | Umgebung |
| --- | --- | --- | --- |
| REQ-VAR-01 | U | ArtifactVariantsTest | CI |
| REQ-VAR-02 | G | DedicatedServerBootstrapGameTest | CI + SR |
| REQ-VAR-03 | V | single_player_container_creation.sh | SR |
| REQ-VAR-04 | U | ClientArtifactExclusionTest | CI |
| REQ-VAR-05 | V | minimal_client_server_pair.sh | SR |
| REQ-VAR-06 | V | minimal_client_standalone.sh | SR |
| REQ-VAR-07 | U | AdapterClientIsolationTest | CI |
| REQ-ARCH-01 | G | ManagerSingletonGameTest | CI + SR |
| REQ-ARCH-02 | U | NoBlockTickSimulationTest | CI |
| REQ-ARCH-03 | G | DeviceRegistrationGameTest | CI + SR |
| REQ-ARCH-04 | U | AsyncDockerAdapterTest | CI |
| REQ-ARCH-05 | S | saved_data_persistence.sh | SR |
| REQ-ARCH-06 | U | DirtyFlagRecomputeTest | CI |
| REQ-ARCH-07 | U | VersionAdapterBoundaryTest | CI |
| REQ-BLK-01 | U | BlockEntityStorageTest | CI |
| REQ-BLK-02 | U | BlockStatePropertiesTest | CI |
| REQ-BLK-03 | G | BlockMechanicsGameTestSuite (cable_adjacency, cable_adjacency_reverse) | CI + SR |
| REQ-BLK-04 | G | BlockMechanicsGameTestSuite (switch_line_forms, switch_l_shape_no_multiblock) | CI + SR |
| REQ-BLK-05 | G | BlockMechanicsGameTestSuite (switch_multiblock_state, switch_line_forms) | CI + SR |
| REQ-BLK-06 | G | SwitchPrimaryMigrationGameTest | CI + SR |
| REQ-BLK-07 | G | ItemIdentityComponentsGameTest | CI + SR |
| REQ-BLK-08 | G | DeviceBreakStopGameTest | SR |
| REQ-BLK-09 | G | ItemDestructionCleanupGameTest | SR |
| REQ-BLK-10 | G | FreshPlacementContainerGameTest | SR |
| REQ-BLK-11 | G | RebindPlacementGameTest | SR |
| REQ-BLK-12 | G | DuplicateIdentityPlacementGameTest | SR |
| REQ-BLK-13 | G | DeviceStateSignalsGameTest | CI + SR |
| REQ-BLK-14 | G | PassiveBlocksNoContainerGameTest | CI + SR |
| REQ-NET-01 | U | NetworkIdRangeTest | CI |
| REQ-NET-02 | U | SubnetDerivationTest | CI |
| REQ-NET-03 | U | DeviceIdRangeTest | CI |
| REQ-NET-04 | G | NetworkLifecycleGameTest | SR |
| REQ-NET-05 | I | NetworkCreationParametersIntegrationTest | SR |
| REQ-NET-06 | I | StaticIpAddressIntegrationTest | SR |
| REQ-NET-07 | G | IslandAnchorSelectionGameTest | CI + SR |
| REQ-NET-08 | U | AnchorDeterminismTest | CI |
| REQ-NET-09 | G | PhysicalLinkRequirementGameTest | SR |
| REQ-NET-10 | G | ModemInternetGateGameTest | SR |
| REQ-NET-11 | G | RouterMultiNicGameTest | SR |
| REQ-NET-12 | G | DeviceIdConflictGameTest | CI + SR |
| REQ-NET-13 | V | device_identity_display.sh | SR |
| REQ-GRAPH-01 | U | GraphLibraryEmbeddingTest | CI |
| REQ-GRAPH-02 | U | FastutilMappingTest | CI |
| REQ-GRAPH-03 | U | NetworkGraphModelTest | CI |
| REQ-GRAPH-04 | U | IslandConnectivityTest | CI |
| REQ-GRAPH-05 | U | IncrementalAdjacencyTest | CI |
| REQ-GRAPH-06 | G | SharedMediumGameTest | CI + SR |
| REQ-ENR-01 | G | DevicePowerSourceGameTest | SR |
| REQ-ENR-02 | G | UnpoweredBehaviorGameTest | SR |
| REQ-ENR-03 | G | RepowerRecoveryGameTest | CI + SR |
| REQ-ENR-04 | G | UnpoweredSwitchIslandGameTest | CI + SR |
| REQ-ENR-05 | G | PoePropagationRuleGameTest | CI + SR |
| REQ-ENR-06 | G | PoeInjectorGameTest | CI + SR |
| REQ-ENR-07 | G | PoeSwitchBehaviorGameTest | CI + SR |
| REQ-ENR-08 | G | PoweredStateGameTest | CI + SR |
| REQ-ENR-09 | U | PoeHopCounterTest | CI |
| REQ-ENR-10 | U | PoeMaxHopsConfigTest | CI |
| REQ-ENR-11 | G | PoeExtractorGameTest | CI + SR |
| REQ-ENR-12 | G | PoeDisableGameTest | CI + SR |
| REQ-ENR-13 | G | FeCompatibilityGameTest | SR |
| REQ-ENR-14 | G | ExtractorInjectorChainGameTest | CI + SR |
| REQ-DOC-01 | U | DockerLibraryEmbeddingTest | CI |
| REQ-DOC-02 | U | DockerEndpointConfigTest | CI |
| REQ-DOC-03 | I | ManagedNamesLabelsIntegrationTest | SR |
| REQ-DOC-04 | I | ContainerLifecycleIntegrationTest | SR |
| REQ-DOC-05 | I | ComputerVolumeIntegrationTest | SR |
| REQ-DOC-06 | I | RouterModemStatelessConfigIntegrationTest | SR |
| REQ-DOC-07 | I | ComputerImageOverrideIntegrationTest | SR |
| REQ-DOC-08 | I | RouterModemProfileIntegrationTest | SR |
| REQ-DOC-08.5 | I | OpenwrtImageBuildIntegrationTest | SR |
| REQ-DOC-09 | I | ContainerSecurityIntegrationTest | SR |
| REQ-DOC-10 | I | ResourceLimitsIntegrationTest | SR |
| REQ-DOC-11 | I | ModemUplinkIntegrationTest | SR |
| REQ-DOC-12 | I | NetworkAliasDnsIntegrationTest | SR |
| REQ-DOC-13 | S | daemon_reconnect.sh | SR |
| REQ-DOC-14 | S | server_stop_adoption.sh | SR |
| REQ-DOC-15 | S | orphan_maintenance.sh | SR |
| REQ-BKP-01 | S | export_volumes_command.sh | SR |
| REQ-BKP-02 | S | import_volumes_command.sh | SR |
| REQ-BKP-03 | U | ExportDirectoryConfigTest | CI |
| REQ-BKP-04 | S | automatic_export_interval.sh | SR |
| REQ-BKP-05 | U | ExportFormatTest | CI |
| REQ-BKP-06 | U | ExportCompressionTest | CI |
| REQ-BKP-07 | I | VolumeArchiveTransferIntegrationTest | SR |
| REQ-CHUNK-01 | G | ForcedChunkGameTest | CI + SR |
| REQ-CHUNK-02 | G | TicketReleaseGameTest | CI + SR |
| REQ-CHUNK-03 | U | ChunkLoadingConfigTest | CI |
| REQ-CHUNK-04 | G | ChunkBudgetGameTest | CI + SR |
| REQ-GUI-01 | V | terminal_session.sh | SR |
| REQ-GUI-02 | V | terminal_stream_resize.sh | SR |
| REQ-GUI-03 | V | computer_config_gui.sh | SR |
| REQ-GUI-04 | V | router_config_gui.sh | SR |
| REQ-GUI-05 | V | modem_config_gui.sh | SR |
| REQ-GUI-06 | V | switch_mac_table.sh | SR |
| REQ-GUI-07 | G | GuiPayloadAuthorityGameTest | CI + SR |
| REQ-GUI-08 | V | minimal_client_gui_hint.sh | SR |
| REQ-GUI-09 | U | GuiNoPauseTest | CI |
| REQ-BRW-01 | G | BrowserComputerNetworkGameTest | SR |
| REQ-BRW-02 | G | BrowserLifecycleGameTest | SR |
| REQ-BRW-03 | V | browser_image_policy.sh | SR |
| REQ-BRW-04 | V | browser_rfb_stream.sh | SR |
| REQ-BRW-05 | V | rfb_payload_isolation.sh | SR |
| REQ-BRW-06 | I | VncBindingIntegrationTest | SR |
| REQ-BRW-07 | V | browser_controls.sh | SR |
| REQ-BRW-08 | V | browser_session_limit.sh | SR |
| REQ-BRW-09 | V | vnc_session_lifetime.sh | SR |
| REQ-BRW-10 | U | RfbStreamCoalescingTest | CI |
| REQ-BRW-11 | V | resolution_switch.sh | SR |
| REQ-BRW-12 | I | BrowserResourceLimitsIntegrationTest | SR |
| REQ-BRW-13 | G | BrowserMonitorCraftingGameTest | CI + SR |
| REQ-BRW-14 | G | MekanismBrowserCraftingGameTest | SR |
| REQ-BRW-15 | G | AdminBrowserAvailabilityGameTest | CI + SR |
| REQ-BRW-16 | V | admin_browser_session.sh | SR |
| REQ-BRW-17 | G | AdminBrowserGateGameTest | CI + SR |
| REQ-BRW-18 | V | admin_session_logging.sh | SR |
| REQ-BRW-19 | U | DocumentationExceptionTest | CI |
| REQ-MON-01 | G | MonitorCraftingGameTest | CI + SR |
| REQ-MON-02 | G | BlockMechanicsGameTestSuite (monitor_rectangle_forms) | CI + SR |
| REQ-MON-03 | G | MonitorOrientationGameTest | CI + SR |
| REQ-MON-04 | G | MonitorCableGameTest | CI + SR |
| REQ-MON-05 | G | MonitorSettingsGameTest | CI + SR |
| REQ-MON-06 | G | MonitorUpdateRangeGameTest | CI + SR |
| REQ-MON-07 | G | MonitorTerminalMirrorGameTest | CI + SR |
| REQ-MON-08 | V | monitor_graphic_mode.sh | SR |
| REQ-MON-09 | V | monitor_image_mode.sh | SR |
| REQ-CFG-01 | G | ConfigFileBootstrapGameTest | CI + SR |
| REQ-CFG-02 | G | ConfigKeyCoverageGameTest | CI + SR |
| REQ-CFG-03 | U | SupernetValidationTest | CI |
| REQ-CFG-04 | S | config_effective_change.sh | SR |
| REQ-CFG-05 | V | config_sync.sh | SR |
| REQ-STD-01 | U | ModsTomlVersionTest | CI |
| REQ-STD-02 | U | JarJarMetadataTest | CI |
| REQ-STD-03 | U | DatagenCompletenessTest | CI |
| REQ-STD-04 | G | CreativeTabGameTest | CI + SR |
| REQ-STD-05 | U | UpdateJsonTest | CI |
| REQ-STD-06 | S | modpack_compatibility.sh | SR |
| REQ-STD-07 | U | LanguageFileTest | CI |
| REQ-STD-08 | U | DistributionMetadataTest | CI |
| REQ-STD-09 | G | NoDaemonStartupGameTest | CI + SR |
| REQ-STD-10 | M | REQ-STD-10-asset-style.md | manuell |
| REQ-STD-11 | U | RecipeMaterialPolicyTest | CI |
| REQ-STD-12 | G | VanillaCraftingGameTest | CI + SR |
| REQ-STD-13 | G | MekanismVariantCraftingGameTest | SR |
| REQ-STD-14 | M | REQ-STD-14-license-distribution.md | manuell |
| REQ-TST-01 | U | CoreCoverageGateTest | CI |
| REQ-TST-02 | U | CiPipelineDefinitionTest | CI |
| REQ-TST-03 | I | DockerAvailabilityGuardIntegrationTest | SR |
| REQ-TST-04 | G | BlockMechanicsGameTestSuite | CI + SR |
| REQ-TST-05 | U | DualBranchBuildTest | CI |
| REQ-TST-06 | U | TraceabilityIntegrityTest | CI |
| REQ-SND-01 | U | SoundAssetsTest | CI |
| REQ-SND-02 | U | SoundAssetsTest | CI |
| REQ-SND-03 | G | BlockMechanicsGameTestSuite (GUI open path) | CI + SR |
| REQ-SND-04 | U | SoundAssetsTest | CI |
| REQ-SND-05 | U | SoundAssetsTest | CI |
| REQ-LOG-01 | U | ModLogSourceTest | CI |
| REQ-LOG-02 | U | ModLogSourceTest | CI |
| REQ-LOG-03 | U | ModLogSourceTest | CI |
