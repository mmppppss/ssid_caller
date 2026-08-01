package com.mmppppss.bytes;

public class NumberModel {
		private int id;
		private String label;
		private String code;

		public NumberModel(int id, String label, String code) {
			this.id = id; this.label = label; this.code = code;
		}
		public int getId() { return id; }
		public String getLabel() { return label; }
		public String getCode() { return code; }
}
