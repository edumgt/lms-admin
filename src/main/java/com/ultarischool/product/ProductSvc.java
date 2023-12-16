package com.ultarischool.product;

import java.util.List;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import com.ultarischool.course.CourseVO;

@SuppressWarnings("unused")
@Service
public class ProductSvc implements com.ultarischool.product.productMapper {

	@Autowired
	private SqlSessionTemplate sqlSession;
	@Autowired
	private DataSourceTransactionManager txManager;

	/* 주문 엑셀 다운로드 */
	public List<product> ordbookExcel() {
		return sqlSession.selectList("ordbookExcel");

	}
	
	/* 교재 판매 이력 목록 */
	public List<product> selBookSellList(productExample example) {
		return sqlSession.selectList("selBookSellList", example);
	}

	/* 교재 상세 */
	public product selectBook(String prdcode) {
		return sqlSession.selectOne("selectByPrimaryKeyProduct", prdcode);

	}

	/* 교재 배송 엑셀 업로드 */
	public void upBasketSongJang(product record) {
		sqlSession.update("upBasketSongJang", record);

	}

	/* 쿠폰 엑셀 업로드 */
	public void insExCpnUser(product record) {
		sqlSession.update("insExCpnUser", record);

	}

	/* 교재 수정 */
	public int updateProduct(product record) {
		sqlSession.update("updateProduct", record);
		return 0;
	}

	

	/* 교재 판매 이력 상세 */
	public product selBookSellOne(String sn) {
		return sqlSession.selectOne("selBookSellOne", sn);
	}

	/* 교재 정보 목록 */
	public List<product> selBkList(productExample example) {
		return sqlSession.selectList("selectByExampleProduct", example);
	}

	/* 교재 중 종류 목록 */
	public List<product> selPrCat001() {
		return sqlSession.selectList("selPrCat001");
	}

	/* 교재 주문 삭제 */
	public void delSell(String idx) {
		sqlSession.delete("delSell", idx);
	}

	/* 교재 주문 상태 취소 */
	public void upSellCancel(String idx) {
		sqlSession.update("upSellCancel", idx);
	}

	/* 교재 주문 택배입력 */
	public void selBookUp(product record) {
		sqlSession.delete("selBookUp", record);
	}

	public List<product> selCTT120() {
		return sqlSession.selectList("slTTPPList");
	}

	@Override
	public List<product> selectByExample(productExample example) {
		return sqlSession.selectList("selectByExampleProduct", example);
	}

	@Override
	public product selectByPrimaryKey(Integer sn) {
		return sqlSession.selectOne("", sn);

	}

	@Override
	public int deleteByExample(productExample example) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int deleteByPrimaryKey(Integer sn) {
		// TODO Auto-generated method stub
		return 0;
	}

	/* 교재 저장 */
	@Override
	public int insert(product record) {
		sqlSession.insert("insertProduct", record);
		return 0;
	}

	/* cprelation insert */
	public void insPrdr(product record) {
		sqlSession.insert("insPrdr", record);

	}

	/* 최종 입력 max sn 비교 product code */
	public String selMaxProByIdx() {
		return sqlSession.selectOne("selMaxProByIdx");

	}

	@Override
	public int countByExample(productExample example) {
		return sqlSession.selectOne("countByExampleProduct", example);
	}

	@Override
	public int insertSelective(product record) {
		// TODO Auto-generated method stub
		return 0;
	}

	/* 구매 카운팅 */
	public int countByExample2(productExample example) {
		return sqlSession.selectOne("countByExampleBasket", example);
	}
	
	

	@Override
	public int updateByExampleSelective(product record, productExample example) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int updateByExample(product record, productExample example) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int updateByPrimaryKeySelective(product record) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int updateByPrimaryKey(product record) {
		// TODO Auto-generated method stub
		return 0;
	}

	public void batchUpBasket() {
		sqlSession.update("batchUpBasket");
	}

	public void delete(String prdcode) {
		sqlSession.delete("deleteProduct", prdcode);

	}

}
