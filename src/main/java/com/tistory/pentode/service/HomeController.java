package com.tistory.pentode.service;

import javax.annotation.Resource;


import org.springframework.stereotype.Controller;


import com.tistory.pentode.service.BoardService;


@Controller
public class HomeController {
	
	@Resource(name = "boardService")
	private BoardService boardService;
	
	
}
