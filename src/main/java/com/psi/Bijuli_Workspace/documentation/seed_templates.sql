-- Document Templates Seed — coordinate-based fields
-- A4 canvas: 794 x 1123 px (96dpi)
-- Org header occupies top ~80px
-- Ref/Date bar at y=88
-- Content starts around y=140

INSERT INTO document_templates
  (template_name, fields_json, active, created_at, updated_at)
VALUES

-- ── Official Letter ─────────────────────────────────────────────────────────
('Official Letter',
 '[
   {
     "id": "ol-subject",
     "type": "text",
     "label": "Subject",
     "placeholder": "Enter subject of the letter...",
     "required": true,
     "x": 147, "y": 148,
     "width": 500, "height": 32,
     "style": {
       "fontFamily": "Times New Roman",
       "fontSize": 13,
       "fontWeight": "bold",
       "fontStyle": "normal",
       "textDecoration": "underline",
       "textAlign": "center",
       "color": "#000000",
       "lineHeight": 1.4,
       "borderStyle": "none"
     }
   },
   {
     "id": "ol-salutation",
     "type": "text",
     "label": "Salutation",
     "placeholder": "Respected Sir/Madam,",
     "required": false,
     "x": 48, "y": 200,
     "width": 300, "height": 28,
     "style": {
       "fontFamily": "Times New Roman",
       "fontSize": 12,
       "fontWeight": "normal",
       "fontStyle": "normal",
       "textDecoration": "none",
       "textAlign": "left",
       "color": "#000000",
       "lineHeight": 1.4,
       "borderStyle": "none"
     }
   },
   {
     "id": "ol-body",
     "type": "textarea",
     "label": "Body",
     "placeholder": "Write the main content of the letter here...",
     "required": true,
     "x": 48, "y": 244,
     "width": 698, "height": 520,
     "style": {
       "fontFamily": "Times New Roman",
       "fontSize": 12,
       "fontWeight": "normal",
       "fontStyle": "normal",
       "textDecoration": "none",
       "textAlign": "justify",
       "color": "#000000",
       "lineHeight": 1.8,
       "borderStyle": "none"
     }
   },
   {
     "id": "ol-sig-name",
     "type": "text",
     "label": "Signatory Name",
     "placeholder": "Full Name",
     "required": false,
     "x": 520, "y": 820,
     "width": 230, "height": 28,
     "style": {
       "fontFamily": "Times New Roman",
       "fontSize": 12,
       "fontWeight": "bold",
       "fontStyle": "normal",
       "textDecoration": "none",
       "textAlign": "left",
       "color": "#000000",
       "lineHeight": 1.4,
       "borderStyle": "none"
     }
   },
   {
     "id": "ol-sig-desig",
     "type": "text",
     "label": "Designation",
     "placeholder": "Director / Manager",
     "required": false,
     "x": 520, "y": 854,
     "width": 230, "height": 24,
     "style": {
       "fontFamily": "Times New Roman",
       "fontSize": 11,
       "fontWeight": "normal",
       "fontStyle": "normal",
       "textDecoration": "none",
       "textAlign": "left",
       "color": "#000000",
       "lineHeight": 1.4,
       "borderStyle": "none"
     }
   },
   {
     "id": "ol-sig-dept",
     "type": "text",
     "label": "Department",
     "placeholder": "Department / Division",
     "required": false,
     "x": 520, "y": 882,
     "width": 230, "height": 24,
     "style": {
       "fontFamily": "Times New Roman",
       "fontSize": 11,
       "fontWeight": "normal",
       "fontStyle": "normal",
       "textDecoration": "none",
       "textAlign": "left",
       "color": "#333333",
       "lineHeight": 1.4,
       "borderStyle": "none"
     }
   }
 ]',
 true, NOW(), NOW()),

-- ── Internal Memo ────────────────────────────────────────────────────────────
('Internal Memo / Circular',
 '[
   {
     "id": "memo-to",
     "type": "text",
     "label": "To",
     "placeholder": "All Staff / Department Name",
     "required": true,
     "x": 120, "y": 148,
     "width": 400, "height": 28,
     "style": {
       "fontFamily": "Times New Roman",
       "fontSize": 12,
       "fontWeight": "normal",
       "fontStyle": "normal",
       "textDecoration": "none",
       "textAlign": "left",
       "color": "#000000",
       "lineHeight": 1.4,
       "borderStyle": "bottom"
     }
   },
   {
     "id": "memo-subject",
     "type": "text",
     "label": "Subject / Re",
     "placeholder": "Purpose of this memo...",
     "required": true,
     "x": 48, "y": 196,
     "width": 698, "height": 32,
     "style": {
       "fontFamily": "Times New Roman",
       "fontSize": 14,
       "fontWeight": "bold",
       "fontStyle": "normal",
       "textDecoration": "underline",
       "textAlign": "center",
       "color": "#000000",
       "lineHeight": 1.4,
       "borderStyle": "none"
     }
   },
   {
     "id": "memo-body",
     "type": "textarea",
     "label": "Memo Content",
     "placeholder": "Write the memo content here...",
     "required": true,
     "x": 48, "y": 248,
     "width": 698, "height": 560,
     "style": {
       "fontFamily": "Times New Roman",
       "fontSize": 12,
       "fontWeight": "normal",
       "fontStyle": "normal",
       "textDecoration": "none",
       "textAlign": "justify",
       "color": "#000000",
       "lineHeight": 1.8,
       "borderStyle": "none"
     }
   },
   {
     "id": "memo-sig",
     "type": "text",
     "label": "Signed By",
     "placeholder": "Name and Designation",
     "required": false,
     "x": 48, "y": 860,
     "width": 280, "height": 28,
     "style": {
       "fontFamily": "Times New Roman",
       "fontSize": 12,
       "fontWeight": "bold",
       "fontStyle": "normal",
       "textDecoration": "none",
       "textAlign": "left",
       "color": "#000000",
       "lineHeight": 1.4,
       "borderStyle": "none"
     }
   }
 ]',
 true, NOW(), NOW()),

-- ── Public Notice ────────────────────────────────────────────────────────────
('Public Notice',
 '[
   {
     "id": "notice-heading",
     "type": "text",
     "label": "Notice Heading",
     "placeholder": "NOTICE",
     "required": true,
     "x": 147, "y": 148,
     "width": 500, "height": 36,
     "style": {
       "fontFamily": "Times New Roman",
       "fontSize": 18,
       "fontWeight": "bold",
       "fontStyle": "normal",
       "textDecoration": "underline",
       "textAlign": "center",
       "color": "#000000",
       "lineHeight": 1.3,
       "borderStyle": "none"
     }
   },
   {
     "id": "notice-body",
     "type": "textarea",
     "label": "Notice Body",
     "placeholder": "Write the notice content here...",
     "required": true,
     "x": 48, "y": 204,
     "width": 698, "height": 600,
     "style": {
       "fontFamily": "Times New Roman",
       "fontSize": 12,
       "fontWeight": "normal",
       "fontStyle": "normal",
       "textDecoration": "none",
       "textAlign": "justify",
       "color": "#000000",
       "lineHeight": 1.8,
       "borderStyle": "none"
     }
   },
   {
     "id": "notice-sig-name",
     "type": "text",
     "label": "Signatory",
     "placeholder": "Name & Designation",
     "required": false,
     "x": 520, "y": 860,
     "width": 230, "height": 28,
     "style": {
       "fontFamily": "Times New Roman",
       "fontSize": 12,
       "fontWeight": "bold",
       "fontStyle": "normal",
       "textDecoration": "none",
       "textAlign": "right",
       "color": "#000000",
       "lineHeight": 1.4,
       "borderStyle": "none"
     }
   }
 ]',
 true, NOW(), NOW());
