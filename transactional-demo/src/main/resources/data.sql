INSERT INTO agents (id, name, active_order_count, status, current_zone, capacity, version) VALUES
  ('AGT-001', 'Priya Sharma',  2, 'BUSY',      'Koramangala', 4, 0),
  ('AGT-002', 'Rahul Verma',   0, 'AVAILABLE', 'Indiranagar', 4, 0),
  ('AGT-003', 'Ananya Iyer',   1, 'BUSY',      'Whitefield',  4, 0),
  ('AGT-004', 'Kiran Nair',    0, 'AVAILABLE', 'Jayanagar',   4, 0),
  ('AGT-005', 'Deepak Mehta',  3, 'BUSY',      'Bellandur',   4, 0);

INSERT INTO orders (id, description, assigned_agent_id, status, created_at, zone, weight_class, sla_deadline, version) VALUES
  ('ORD-001', 'Electronics - Koramangala to Indiranagar', 'AGT-001', 'ASSIGNED', CURRENT_TIMESTAMP, 'Koramangala', 'MEDIUM', DATEADD('HOUR', 4, CURRENT_TIMESTAMP), 0),
  ('ORD-002', 'Groceries - HSR Layout to BTM',             'AGT-001', 'ASSIGNED', CURRENT_TIMESTAMP, 'HSR Layout',  'LIGHT',  DATEADD('HOUR', 3, CURRENT_TIMESTAMP), 0),
  ('ORD-003', 'Pharma - Whitefield to Marathahalli',       'AGT-003', 'ASSIGNED', CURRENT_TIMESTAMP, 'Whitefield',  'LIGHT',  DATEADD('HOUR', 2, CURRENT_TIMESTAMP), 0),
  ('ORD-004', 'Documents - MG Road to Jayanagar',          'AGT-005', 'ASSIGNED', CURRENT_TIMESTAMP, 'MG Road',     'LIGHT',  DATEADD('HOUR', 5, CURRENT_TIMESTAMP), 0),
  ('ORD-005', 'Food - Bellandur to Electronic City',       'AGT-005', 'ASSIGNED', CURRENT_TIMESTAMP, 'Bellandur',   'LIGHT',  DATEADD('HOUR', 1, CURRENT_TIMESTAMP), 0),
  ('ORD-006', 'Apparel - Malleshwaram to Rajajinagar',     'AGT-005', 'ASSIGNED', CURRENT_TIMESTAMP, 'Malleshwaram','MEDIUM', DATEADD('HOUR', 6, CURRENT_TIMESTAMP), 0),
  ('ORD-007', 'Books - Banashankari to JP Nagar',          'AGT-003', 'ASSIGNED', CURRENT_TIMESTAMP, 'Banashankari','MEDIUM', DATEADD('HOUR', 4, CURRENT_TIMESTAMP), 0),
  ('ORD-008', 'Hardware - Peenya to Yeshwanthpur',         'AGT-001', 'ASSIGNED', CURRENT_TIMESTAMP, 'Peenya',      'HEAVY',  DATEADD('HOUR', 8, CURRENT_TIMESTAMP), 0);
