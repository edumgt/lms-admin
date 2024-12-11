<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<script src="https://unpkg.com/@wangeditor/editor@latest/dist/index.js"></script>
<script>
const E = window.wangEditor;
E.i18nChangeLanguage('en');
const { createEditor, createToolbar } = window.wangEditor;
const editor = createEditor({
    selector: '#editor-container',
    config: {
    	MENU_CONF: {
    		fontFamily: {
    			    fontFamilyList: [
    			    	{ name: 'Noto Sans KR', value: 'Noto Sans KR' },
    			    	{ name: 'Malgun Gothic', value: 'Malgun Gothic' },
    			    	{ name: 'sans-serif', value: 'sans-serif' },
    			        'Arial',
    			        'Tahoma',
    			        'Verdana',
    			        { name: 'Tahoma', value: 'Tahoma' },
    			    ]
    			},
    			
    		uploadImage:{
   			
    					withCredentials: false,
    					metaWithUrl: true,
    					server: 'https://www.khenglish.kr/khadmin/image3',
    				    fieldName: 'file'
    				    
    			},
    			
    		fontSize:{
    		    fontSizeList: [
    		    	'12px',
    		        '14px',
    		        '16px',
    		        '18px',
    		        '20px', 
    		        '30px',
    		        '40px',
    		    ]
    			},
    			
    		color:{
    		    colors: ['#003458', '#ff7f00', '#355D42', '#964b00', '#0080ff', '#fff' , '#333']
    			},
    			
    		bgColor:{
    			colors: ['#003458', '#ff7f00', '#355D42', '#964b00', '#0080ff', '#fff' , '#333']
    			}
          },
		
      },
    mode: 'default', 
});
const toolbar = createToolbar({editor,selector: '#toolbar-container',config: {},mode: 'default', });
</script>


