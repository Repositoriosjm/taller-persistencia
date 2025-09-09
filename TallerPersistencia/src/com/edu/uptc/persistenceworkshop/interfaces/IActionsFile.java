package com.edu.uptc.persistenceworkshop.interfaces;

import com.edu.uptc.persistenceworkshop.enums.ETypeFile;

public interface IActionsFile {
	public void loadFile(ETypeFile eTypeFile);
	public void dumpFile(ETypeFile eTypeFile);
}
