-- Root Admin
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)
VALUES ('FEA1', '2025-07-07 10:48:26.206', 0, 'Admin', null, true);


-- Marketplace (under Admin)
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA2', '2025-07-07 10:48:26.206', 1, 'MarketPlace', 'FEA1', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA3', '2025-07-07 10:48:26.206', 1, 'Vendors', 'FEA2', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA4', '2025-07-07 10:48:26.206', 1, 'Vendor Reviews', 'FEA2', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA5', '2025-07-07 10:48:26.206', 1, 'Vendor Flag Reason', 'FEA2', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA6', '2025-07-07 10:48:26.206', 1, 'Product Reviews', 'FEA2', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA7', '2025-07-07 10:48:26.206', 1, 'Product Flag Reason', 'FEA2', true);

-- Customers and subfeatures
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA8', '2025-07-07 10:48:26.206', 0, 'Customers', null, true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA15', '2025-07-07 10:48:26.206', 1, 'Customers List', 'FEA8', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA16', '2025-07-07 10:48:26.206', 1, 'Groups', 'FEA8', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA17', '2025-07-07 10:48:26.206', 1, 'Reviews', 'FEA8', true);

-- Remaining Marketplace features
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA9', '2025-07-07 10:48:26.206', 1, 'Reports', 'FEA2', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA10', '2025-07-07 10:48:26.206', 1, 'Enquiry', 'FEA2', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA11', '2025-07-07 10:48:26.206', 0, 'Catalog', null, true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA12', '2025-07-07 10:48:26.206', 0, 'Settings', null, true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA13', '2025-07-07 10:48:26.206', 0, 'Marketing', null, true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA14', '2025-07-07 10:48:26.206', 1, 'Notification', 'FEA2', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA18', '2025-07-07 10:48:26.206', 0, 'CMS', null, true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA19', '2025-07-07 10:48:26.206', 1, 'Media', 'FEA18', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA20', '2025-07-07 10:48:26.206', 1, 'Pages', 'FEA18', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA21', '2025-07-07 10:48:26.206', 1, 'FAQs', 'FEA18', true);

-- Sales
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA22', '2025-07-07 10:48:26.206', 0, 'Sales', null, true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA23', '2025-07-07 10:48:26.206', 1, 'Order Transactions', 'FEA22', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA24', '2025-07-07 10:48:26.206', 1, 'Shipments', 'FEA22', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA25', '2025-07-07 10:48:26.206', 1, 'Invoices', 'FEA22', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA26', '2025-07-07 10:48:26.206', 1, 'Return Orders', 'FEA22', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA27', '2025-07-07 10:48:26.206', 1, 'Orders', 'FEA22', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA28', '2025-07-07 10:48:26.206', 1, 'Refunds', 'FEA22', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA29', '2025-07-07 10:48:26.206', 1, 'Transactions', 'FEA22', true);

-- Settings and related features
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA30', '2025-07-07 10:48:26.206', 1, 'Users', 'FEA12', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA31', '2025-07-07 10:48:26.206', 1, 'Locales', 'FEA12', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA32', '2025-07-07 10:48:26.206', 1, 'Admin Menu Management', 'FEA12', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA33', '2025-07-07 10:48:26.206', 1, 'Currencies', 'FEA12', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA34', '2025-07-07 10:48:26.206', 1, 'Exchange Rates', 'FEA12', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA35', '2025-07-07 10:48:26.206', 1, 'Inventory Sources', 'FEA12', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA36', '2025-07-07 10:48:26.206', 1, 'Taxes', 'FEA12', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA37', '2025-07-07 10:48:26.206', 1, 'Sliders', 'FEA2', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA38', '2025-07-07 10:48:26.206', 1, 'Themes', 'FEA12', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA39', '2025-07-07 10:48:26.206', 1, 'Channels', 'FEA12', true);



-- Catalog
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA40', '2025-07-07 10:48:26.206', 1, 'Products', 'FEA11', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA41', '2025-07-07 10:48:26.206', 1, 'Categories', 'FEA11', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA42', '2025-07-07 10:48:26.206', 1, 'Attributes', 'FEA11', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA43', '2025-07-07 10:48:26.206', 1, 'Attribute Families', 'FEA11', true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA44', '2025-07-07 10:48:26.206', 0, 'Configure', null, true);
INSERT INTO cv_master_service.tbl_feature (feature_id, created_at, feature_level, feature_name, feature_parent, status)  VALUES  ('FEA45', '2025-07-07 10:48:26.206', 1, 'System Configure','FEA44', true);

SELECT setval('cv_master_service.feature_sequence', 45, true);