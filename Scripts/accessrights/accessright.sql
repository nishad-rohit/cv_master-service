
INSERT INTO cv_master_service.tbl_locales(locale_id, code, name, created_at, updated_at, direction, locale_image) VALUES
                                                                                                                      ('LCL1', 'en', 'English', '2023-10-17 14:58:58.619', '2023-10-17 14:58:58.619', 'LTR', null);




INSERT INTO cv_master_service.tbl_accessrights (accessrights_id, accessrights_name, created_at,updated_at) VALUES ('AR1', 'Create', '2023-11-21 15:23:26.206', '2023-11-21 15:23:26.206');
INSERT INTO cv_master_service.tbl_accessrights (accessrights_id, accessrights_name, created_at, updated_at) VALUES ('AR2', 'Edit', '2023-11-21 15:23:26.206', '2023-11-21 15:23:26.206');
INSERT INTO cv_master_service.tbl_accessrights (accessrights_id, accessrights_name, created_at, updated_at) VALUES ('AR3', 'View', '2023-11-21 15:23:26.206', '2023-11-21 15:23:26.206');
INSERT INTO cv_master_service.tbl_accessrights (accessrights_id, accessrights_name, created_at, updated_at) VALUES ('AR4', 'Delete', '2023-11-21 15:23:26.206', '2023-11-21 15:23:26.206');
INSERT INTO cv_master_service.tbl_accessrights (accessrights_id, accessrights_name, created_at, updated_at) VALUES ('AR5', 'Disable', '2023-11-21 15:23:26.206', '2023-11-21 15:23:26.206');
INSERT INTO cv_master_service.tbl_accessrights (accessrights_id, accessrights_name, created_at, updated_at) VALUES ('AR6', 'Print', '2023-11-21 15:23:26.206', '2023-11-21 15:23:26.206');
INSERT INTO cv_master_service.tbl_accessrights (accessrights_id, accessrights_name, created_at, updated_at) VALUES ('AR7', 'Export', '2023-11-21 15:23:26.206', '2023-11-21 15:23:26.206');
INSERT INTO cv_master_service.tbl_accessrights (accessrights_id, accessrights_name, created_at, updated_at) VALUES ('AR8', 'Import', '2023-11-21 15:23:26.206', '2023-11-21 15:23:26.206');
INSERT INTO cv_master_service.tbl_accessrights (accessrights_id, accessrights_name, created_at, updated_at) VALUES ('AR9', 'Cancel', '2023-11-21 15:23:26.206', '2023-11-21 15:23:26.206');
INSERT INTO cv_master_service.tbl_accessrights (accessrights_id, accessrights_name, created_at, updated_at) VALUES ('AR10', 'Request', '2023-11-21 15:23:26.206', '2023-11-21 15:23:26.206');
INSERT INTO cv_master_service.tbl_accessrights (accessrights_id, accessrights_name, created_at, updated_at) VALUES ('AR11', 'Approve', '2023-11-21 15:23:26.206', '2023-11-21 15:23:26.206');
INSERT INTO cv_master_service.tbl_accessrights (accessrights_id, accessrights_name, created_at, updated_at) VALUES ('AR12', 'Pre Approve', '2023-11-21 15:23:26.206', '2023-11-21 15:23:26.206');
SELECT setval('cv_master_service.accessrights_sequence', 12);

select * from cv_master_service.tbl_accessrights;



